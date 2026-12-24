//! tar.xz (Java runtimes) and 7z (file manager).

use sevenz_rust2::encoder_options::{AesEncoderOptions, Bzip2Options, Lzma2Options};
use sevenz_rust2::{
    ArchiveEntry, ArchiveReader, ArchiveWriter, EncoderConfiguration, Password, SourceReader,
};
use std::fs::{self, File};
use std::io::{self, Read, Write};
use std::path::{Component, Path, PathBuf};

/// Progress and cancellation; `false` stops the work with an error.
pub trait Listener {
    fn entry(&mut self, name: &str) -> bool;
    fn bytes(&mut self, count: usize) -> bool;
}

fn cancelled() -> io::Error {
    io::Error::other("cancelled")
}

/// Relative path that stays inside the output directory, or `None`.
fn safe_relative(name: &str) -> Option<PathBuf> {
    let name = name.replace('\\', "/");
    let mut out = PathBuf::new();
    for part in Path::new(&name).components() {
        match part {
            Component::Normal(p) => out.push(p),
            Component::CurDir => {}
            Component::ParentDir if out.pop() => {}
            _ => return None,
        }
    }
    (!out.as_os_str().is_empty()).then_some(out)
}

pub fn untar_xz(input: impl Read, out: &Path, listener: &mut dyn Listener) -> io::Result<()> {
    fs::create_dir_all(out)?;
    let mut tar = tar::Archive::new(liblzma::read::XzDecoder::new(input));
    for entry in tar.entries()? {
        let mut entry = entry?;
        let name = String::from_utf8_lossy(&entry.path_bytes()).into_owned();
        if !listener.entry(&name) {
            return Err(cancelled());
        }
        // "./" is the root itself
        let Some(relative) = safe_relative(&name) else {
            if name.contains("..") {
                return Err(io::Error::other(format!("unsafe entry path: {name}")));
            }
            continue;
        };
        let target = out.join(relative);
        if let Some(parent) = target.parent() {
            fs::create_dir_all(parent)?;
        }
        let kind = entry.header().entry_type();
        if kind.is_symlink() {
            if let Some(link) = entry.link_name()? {
                let _ = fs::remove_file(&target);
                // a runtime still works without a link the file system refuses
                #[cfg(unix)]
                let _ = std::os::unix::fs::symlink(link, &target);
            }
        } else if kind.is_dir() {
            fs::create_dir_all(&target)?;
        } else if fs::metadata(&target).map_or(true, |m| m.len() != entry.size()) {
            io::copy(&mut entry, &mut File::create(&target)?)?;
        }
    }
    Ok(())
}

fn password(text: Option<&str>) -> Password {
    text.map_or_else(Password::empty, Password::new)
}

pub fn extract_7z(
    archive: &Path,
    out: &Path,
    pass: Option<&str>,
    listener: &mut dyn Listener,
) -> io::Result<()> {
    let mut reader = ArchiveReader::open(archive, password(pass)).map_err(io::Error::other)?;
    let mut failure = None;
    reader
        .for_each_entries(|entry, data| {
            let done = write_entry(entry, data, out, listener);
            Ok(done.map_err(|e| failure = Some(e)).is_ok())
        })
        .map_err(io::Error::other)?;
    failure.map_or(Ok(()), Err)
}

fn write_entry(
    entry: &ArchiveEntry,
    data: &mut dyn Read,
    out: &Path,
    listener: &mut dyn Listener,
) -> io::Result<()> {
    let Some(relative) = safe_relative(entry.name()) else {
        // solid blocks need skipped entries to be consumed
        io::copy(data, &mut io::sink())?;
        return Ok(());
    };
    let target = out.join(relative);
    if entry.is_directory() {
        fs::create_dir_all(&target)?;
    } else {
        if let Some(parent) = target.parent() {
            fs::create_dir_all(parent)?;
        }
        let mut file = File::create(&target)?;
        let mut buf = vec![0u8; 64 * 1024];
        loop {
            let n = data.read(&mut buf)?;
            if n == 0 {
                break;
            }
            file.write_all(&buf[..n])?;
            if !listener.bytes(n) {
                return Err(cancelled());
            }
        }
    }
    if !listener.entry(entry.name()) {
        return Err(cancelled());
    }
    Ok(())
}

/// Opens on first read so a large solid archive does not hold every file open.
struct Source<'a, 'l> {
    path: PathBuf,
    name: String,
    file: Option<File>,
    done: bool,
    listener: &'a std::cell::RefCell<&'l mut dyn Listener>,
}

impl Read for Source<'_, '_> {
    fn read(&mut self, buf: &mut [u8]) -> io::Result<usize> {
        if self.done {
            return Ok(0);
        }
        if self.file.is_none() {
            self.file = Some(File::open(&self.path)?);
        }
        let n = self.file.as_mut().map_or(Ok(0), |f| f.read(buf))?;
        let go_on = if n == 0 {
            self.done = true;
            self.file = None;
            self.listener.borrow_mut().entry(&self.name)
        } else {
            self.listener.borrow_mut().bytes(n)
        };
        if go_on { Ok(n) } else { Err(cancelled()) }
    }
}

/// `items` are (file on disk, name in the archive); an empty file path marks a
/// directory. A password gives one solid AES-256 block.
pub fn compress_7z(
    output: &Path,
    items: &[(String, String)],
    pass: Option<&str>,
    bzip2: bool,
    level: u32,
    listener: &mut dyn Listener,
) -> io::Result<()> {
    let level = level.clamp(1, 9);
    let method: EncoderConfiguration = if bzip2 && pass.is_none() {
        Bzip2Options::from_level(level).into()
    } else {
        let mut options = Lzma2Options::from_level(level);
        options.set_dictionary_size(1 << (18 + level.min(7)));
        options.into()
    };
    let mut methods = vec![method];
    if pass.is_some() {
        methods.insert(0, AesEncoderOptions::new(password(pass)).into());
    }
    let mut writer = ArchiveWriter::create(output).map_err(io::Error::other)?;
    writer.set_content_methods(methods);

    let listener = std::cell::RefCell::new(listener);
    let source = |path: &str, name: &str| Source {
        path: path.into(),
        name: name.to_owned(),
        file: None,
        done: false,
        listener: &listener,
    };
    let mut entries = Vec::new();
    let mut readers = Vec::new();
    for (path, name) in items {
        if path.is_empty() {
            writer
                .push_archive_entry::<&[u8]>(ArchiveEntry::new_directory(name), None)
                .map_err(io::Error::other)?;
            continue;
        }
        let entry = ArchiveEntry::from_path(path, name.clone());
        if pass.is_some() {
            entries.push(entry);
            readers.push(SourceReader::new(source(path, name)));
        } else {
            writer
                .push_archive_entry(entry, Some(source(path, name)))
                .map_err(io::Error::other)?;
        }
    }
    if !entries.is_empty() {
        writer
            .push_archive_entries(entries, readers)
            .map_err(io::Error::other)?;
    }
    writer.finish()?;
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    struct Count(usize);

    impl Listener for Count {
        fn entry(&mut self, _: &str) -> bool {
            self.0 += 1;
            true
        }
        fn bytes(&mut self, _: usize) -> bool {
            true
        }
    }

    fn dir(name: &str) -> PathBuf {
        let d = std::env::temp_dir().join(format!("petlib-{name}-{}", std::process::id()));
        let _ = fs::remove_dir_all(&d);
        fs::create_dir_all(&d).unwrap();
        d
    }

    #[test]
    fn seven_zip_round_trip() {
        let d = dir("7z");
        fs::write(d.join("a"), vec![7u8; 100_000]).unwrap();
        fs::write(d.join("empty"), b"").unwrap();
        let file = |n: &str| (d.join(n).to_string_lossy().into_owned(), format!("top/{n}"));
        let items = [(String::new(), "top/".to_owned()), file("a"), file("empty")];
        for (tag, pass, bzip2) in [("plain", None, false), ("bz", None, true), ("aes", Some("pw"), false)] {
            let zip = d.join(format!("{tag}.7z"));
            compress_7z(&zip, &items, pass, bzip2, 5, &mut Count(0)).unwrap();
            let out = d.join(tag);
            let mut count = Count(0);
            extract_7z(&zip, &out, pass, &mut count).unwrap();
            assert_eq!(fs::read(out.join("top/a")).unwrap(), vec![7u8; 100_000]);
            assert!(out.join("top/empty").is_file());
            assert!(count.0 >= 3);
        }
        assert!(extract_7z(&d.join("aes.7z"), &d.join("bad"), Some("no"), &mut Count(0)).is_err());
    }

    #[test]
    fn tar_xz_extracts_and_rejects_traversal() {
        let d = dir("tar");
        let make = |name: &str| {
            let enc = liblzma::write::XzEncoder::new(Vec::new(), 1);
            let mut tar = tar::Builder::new(enc);
            let mut header = tar::Header::new_gnu();
            // written raw: the builder itself refuses ".."
            header.as_gnu_mut().unwrap().name[..name.len()].copy_from_slice(name.as_bytes());
            header.set_size(2);
            header.set_cksum();
            tar.append(&header, &b"hi"[..]).unwrap();
            tar.into_inner().unwrap().finish().unwrap()
        };
        untar_xz(&make("./bin/java")[..], &d.join("out"), &mut Count(0)).unwrap();
        assert_eq!(fs::read(d.join("out/bin/java")).unwrap(), b"hi");
        assert!(untar_xz(&make("../evil")[..], &d.join("out2"), &mut Count(0)).is_err());
        assert!(!d.join("evil").exists());
    }

    /// Writes archives for the commons-compress compatibility check.
    #[test]
    fn write_samples() {
        let Ok(out) = std::env::var("SAMPLE_DIR") else { return };
        let d = PathBuf::from(out);
        fs::write(d.join("a"), b"hello").unwrap();
        let items = [(d.join("a").to_string_lossy().into_owned(), "a".to_owned())];
        compress_7z(&d.join("plain.7z"), &items, None, false, 5, &mut Count(0)).unwrap();
        compress_7z(&d.join("aes.7z"), &items, Some("pw"), false, 5, &mut Count(0)).unwrap();
    }
}

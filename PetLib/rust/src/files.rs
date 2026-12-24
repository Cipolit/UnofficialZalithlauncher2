//! File helpers for the launcher: hashing, mod fingerprints and zip extraction.

use sha1::{Digest, Sha1};
use std::fs::{self, File};
use std::io::{self, Read};
use std::path::{Component, Path};

fn chunks(path: &Path, mut f: impl FnMut(&[u8])) -> io::Result<()> {
    let mut file = File::open(path)?;
    let mut buf = vec![0u8; 64 * 1024];
    loop {
        match file.read(&mut buf) {
            Ok(0) => return Ok(()),
            Ok(n) => f(&buf[..n]),
            Err(e) if e.kind() == io::ErrorKind::Interrupted => {}
            Err(e) => return Err(e),
        }
    }
}

fn hex(bytes: &[u8]) -> String {
    bytes.iter().map(|b| format!("{b:02x}")).collect()
}

pub fn sha1_hex(path: &Path) -> io::Result<String> {
    let mut sha = Sha1::new();
    chunks(path, |c| sha.update(c))?;
    Ok(hex(&sha.finalize()))
}

fn skipped(b: u8) -> bool {
    matches!(b, 0x09 | 0x0a | 0x0d | 0x20)
}

/// SHA-1 and CurseForge MurmurHash2 (whitespace removed, seed 1).
pub fn fingerprints(path: &Path) -> io::Result<(String, u32)> {
    const M: u32 = 0x5bd1_e995;
    let mut sha = Sha1::new();
    let mut len = 0u32;
    chunks(path, |c| {
        sha.update(c);
        len = len.wrapping_add(c.iter().filter(|&&b| !skipped(b)).count() as u32);
    })?;

    let mut h = 1u32 ^ len;
    let (mut word, mut n) = (0u32, 0u32);
    chunks(path, |c| {
        for &b in c.iter().filter(|&&b| !skipped(b)) {
            word |= u32::from(b) << (8 * n);
            n += 1;
            if n == 4 {
                let mut k = word.wrapping_mul(M);
                k ^= k >> 24;
                h = h.wrapping_mul(M) ^ k.wrapping_mul(M);
                (word, n) = (0, 0);
            }
        }
    })?;
    if n > 0 {
        h = (h ^ word).wrapping_mul(M);
    }
    h ^= h >> 13;
    h = h.wrapping_mul(M);
    h ^= h >> 15;
    Ok((hex(&sha.finalize()), h))
}

/// Extracts every entry under `prefix`. Any entry this cannot handle safely
/// (traversal, non UTF-8 name, encryption, other compression) is an error, so
/// the caller can fall back to the Java extractor.
pub fn extract(zip: &Path, prefix: &str, out: &Path) -> io::Result<()> {
    let prefix = match prefix {
        "" => String::new(),
        p if p.ends_with('/') => p.to_owned(),
        p => format!("{p}/"),
    };
    let mut archive = zip::ZipArchive::new(File::open(zip)?).map_err(io::Error::other)?;
    fs::create_dir_all(out)?;
    for i in 0..archive.len() {
        let mut entry = archive.by_index(i).map_err(io::Error::other)?;
        let name = std::str::from_utf8(entry.name_raw()).map_err(io::Error::other)?;
        let Some(relative) = name.strip_prefix(&prefix).filter(|r| !r.is_empty()) else {
            continue;
        };
        let safe = !relative.contains("..\\")
            && Path::new(relative)
                .components()
                .all(|c| matches!(c, Component::Normal(_) | Component::CurDir));
        if !safe {
            return Err(io::Error::other("unsafe entry path"));
        }
        let target = out.join(relative);
        if relative.ends_with('/') {
            fs::create_dir_all(&target)?;
            continue;
        }
        if let Some(parent) = target.parent() {
            fs::create_dir_all(parent)?;
        }
        io::copy(&mut entry, &mut File::create(&target)?)?;
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::io::Write;

    fn dir(name: &str) -> std::path::PathBuf {
        let d = std::env::temp_dir().join(format!("petlib-{name}-{}", std::process::id()));
        fs::create_dir_all(&d).unwrap();
        d
    }

    #[test]
    fn hashes_match_reference() {
        let f = dir("hash").join("f");
        fs::write(&f, b"abc").unwrap();
        assert_eq!(sha1_hex(&f).unwrap(), "a9993e364706816aba3e25717850c26c9cd0d89d");
        // larger than one read buffer, with skipped bytes and a tail
        let data: Vec<u8> = (0..200_003u32).map(|i| (i * 31 % 251) as u8).collect();
        fs::write(&f, &data).unwrap();
        assert_eq!(fingerprints(&f).unwrap().1, 1758430126);
        assert!(sha1_hex(&f.join("missing")).is_err());
    }

    fn make_zip(path: &Path, entries: &[&str]) {
        let mut w = zip::ZipWriter::new(File::create(path).unwrap());
        for name in entries {
            w.start_file(*name, zip::write::SimpleFileOptions::default()).unwrap();
            w.write_all(b"data").unwrap();
        }
        w.finish().unwrap();
    }

    #[test]
    fn extracts_prefix_and_rejects_traversal() {
        let d = dir("zip");
        let zip = d.join("a.zip");
        make_zip(&zip, &["overrides/mods/x.jar", "manifest.json"]);
        extract(&zip, "overrides", &d.join("out")).unwrap();
        assert_eq!(fs::read(d.join("out/mods/x.jar")).unwrap(), b"data");
        assert!(!d.join("out/manifest.json").exists());

        make_zip(&zip, &["../evil"]);
        assert!(extract(&zip, "", &d.join("out2")).is_err());
        assert!(!d.join("evil").exists());
    }
}

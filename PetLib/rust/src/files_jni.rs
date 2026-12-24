//! JNI entry points of `com.movtery.petlib.NativeFiles`. Failures return null or
//! false; the Java side then uses its own implementation.

use crate::{archive, files};
use jni::objects::{JClass, JObject, JObjectArray, JString, JValue};
use jni::sys::{jboolean, jint, jstring};
use jni::JNIEnv;
use std::io::{self, Read};
use std::panic::{catch_unwind, AssertUnwindSafe};
use std::path::PathBuf;

fn text(env: &mut JNIEnv, s: &JString) -> Option<String> {
    env.get_string(s).ok().map(Into::into)
}

fn java_string(env: &mut JNIEnv, s: Option<String>) -> jstring {
    s.and_then(|s| env.new_string(s).ok())
        .map_or(std::ptr::null_mut(), JString::into_raw)
}

#[no_mangle]
pub extern "system" fn Java_com_movtery_petlib_NativeFiles_nativeSha1<'l>(
    mut env: JNIEnv<'l>,
    _: JClass<'l>,
    path: JString<'l>,
) -> jstring {
    let result = text(&mut env, &path).and_then(|p| {
        catch_unwind(|| files::sha1_hex(&PathBuf::from(p)).ok()).ok()?
    });
    java_string(&mut env, result)
}

/// Returns "sha1:murmur2".
#[no_mangle]
pub extern "system" fn Java_com_movtery_petlib_NativeFiles_nativeFingerprints<'l>(
    mut env: JNIEnv<'l>,
    _: JClass<'l>,
    path: JString<'l>,
) -> jstring {
    let result = text(&mut env, &path).and_then(|p| {
        catch_unwind(|| files::fingerprints(&PathBuf::from(p)).ok()).ok()?
    });
    java_string(&mut env, result.map(|(sha, murmur)| format!("{sha}:{murmur}")))
}

#[no_mangle]
pub extern "system" fn Java_com_movtery_petlib_NativeFiles_nativeExtract<'l>(
    mut env: JNIEnv<'l>,
    _: JClass<'l>,
    zip: JString<'l>,
    prefix: JString<'l>,
    out: JString<'l>,
) -> jboolean {
    let (Some(zip), Some(prefix), Some(out)) = (
        text(&mut env, &zip),
        text(&mut env, &prefix),
        text(&mut env, &out),
    ) else {
        return 0;
    };
    let done = catch_unwind(AssertUnwindSafe(|| {
        files::extract(&PathBuf::from(zip), &prefix, &PathBuf::from(out)).is_ok()
    }));
    jboolean::from(done.unwrap_or(false))
}

/// Calls `NativeFiles.Listener`; a Java exception counts as "stop".
struct JavaListener<'a, 'l> {
    env: JNIEnv<'l>,
    target: &'a JObject<'l>,
}

impl JavaListener<'_, '_> {
    fn check(&mut self, result: jni::errors::Result<bool>) -> bool {
        result.unwrap_or_else(|_| {
            let _ = self.env.exception_clear();
            false
        })
    }
}

impl archive::Listener for JavaListener<'_, '_> {
    fn entry(&mut self, name: &str) -> bool {
        let target = self.target;
        let result = self.env.with_local_frame(4, |env| {
            let name = env.new_string(name)?;
            env.call_method(target, "onEntry", "(Ljava/lang/String;)Z", &[JValue::Object(&name)])?
                .z()
        });
        self.check(result)
    }

    fn bytes(&mut self, count: usize) -> bool {
        let result = self
            .env
            .call_method(self.target, "onBytes", "(I)Z", &[JValue::Int(count as jint)])
            .and_then(|v| v.z());
        self.check(result)
    }
}

/// `java.io.InputStream` as a Rust reader.
struct JavaStream<'a, 'l> {
    env: JNIEnv<'l>,
    stream: &'a JObject<'l>,
    array: jni::objects::JByteArray<'l>,
}

impl Read for JavaStream<'_, '_> {
    fn read(&mut self, buf: &mut [u8]) -> io::Result<usize> {
        let len = buf.len().min(64 * 1024) as jint;
        let n = self
            .env
            .call_method(
                self.stream,
                "read",
                "([BII)I",
                &[JValue::Object(&self.array), JValue::Int(0), JValue::Int(len)],
            )
            .and_then(|v| v.i())
            .map_err(|e| {
                let _ = self.env.exception_clear();
                io::Error::other(e)
            })?;
        let n = usize::try_from(n).unwrap_or(0);
        // SAFETY: i8 and u8 have the same layout, n is at most buf.len().
        let out = unsafe { std::slice::from_raw_parts_mut(buf.as_mut_ptr().cast::<i8>(), n) };
        self.env
            .get_byte_array_region(&self.array, 0, out)
            .map_err(io::Error::other)?;
        Ok(n)
    }
}

/// Runs `work`; returns null on success, else the error text.
fn report(env: &mut JNIEnv, work: impl FnOnce() -> Option<io::Result<()>>) -> jstring {
    let error = match catch_unwind(AssertUnwindSafe(work)) {
        Ok(Some(Ok(()))) => None,
        Ok(Some(Err(e))) => Some(e.to_string()),
        _ => Some("native failure".to_owned()),
    };
    java_string(env, error)
}

#[no_mangle]
pub extern "system" fn Java_com_movtery_petlib_NativeFiles_nativeUntarXz<'l>(
    mut env: JNIEnv<'l>,
    _: JClass<'l>,
    stream: JObject<'l>,
    out: JString<'l>,
    listener: JObject<'l>,
) -> jstring {
    let out = text(&mut env, &out);
    // SAFETY: both clones are used only on this thread, during this call.
    let (stream_env, listener_env) = unsafe { (env.unsafe_clone(), env.unsafe_clone()) };
    let array = env.new_byte_array(64 * 1024);
    report(&mut env, || {
        let input = JavaStream { env: stream_env, stream: &stream, array: array.ok()? };
        let mut listener = JavaListener { env: listener_env, target: &listener };
        Some(archive::untar_xz(input, &PathBuf::from(out?), &mut listener))
    })
}

#[no_mangle]
pub extern "system" fn Java_com_movtery_petlib_NativeFiles_nativeExtract7z<'l>(
    mut env: JNIEnv<'l>,
    _: JClass<'l>,
    path: JString<'l>,
    out: JString<'l>,
    password: JString<'l>,
    listener: JObject<'l>,
) -> jstring {
    let path = text(&mut env, &path);
    let out = text(&mut env, &out);
    let password = if password.is_null() { None } else { text(&mut env, &password) };
    // SAFETY: the clone is used only on this thread, during this call.
    let listener_env = unsafe { env.unsafe_clone() };
    report(&mut env, || {
        let mut listener = JavaListener { env: listener_env, target: &listener };
        Some(archive::extract_7z(
            &PathBuf::from(path?),
            &PathBuf::from(out?),
            password.as_deref(),
            &mut listener,
        ))
    })
}

/// `items` alternates disk path and entry name.
#[no_mangle]
pub extern "system" fn Java_com_movtery_petlib_NativeFiles_nativeCompress7z<'l>(
    mut env: JNIEnv<'l>,
    _: JClass<'l>,
    output: JString<'l>,
    items: JObjectArray<'l>,
    password: JString<'l>,
    bzip2: jboolean,
    level: jint,
    listener: JObject<'l>,
) -> jstring {
    let output = text(&mut env, &output);
    let password = if password.is_null() { None } else { text(&mut env, &password) };
    let count = env.get_array_length(&items).unwrap_or(0);
    let mut strings = Vec::new();
    for i in 0..count {
        let item = env.with_local_frame(4, |env| -> jni::errors::Result<String> {
            let item = JString::from(env.get_object_array_element(&items, i)?);
            let value = env.get_string(&item)?.into();
            Ok(value)
        });
        match item {
            Ok(value) => strings.push(value),
            Err(e) => return java_string(&mut env, Some(e.to_string())),
        }
    }
    let pairs: Vec<(String, String)> = strings
        .chunks_exact(2)
        .map(|c| (c[0].clone(), c[1].clone()))
        .collect();
    // SAFETY: the clone is used only on this thread, during this call.
    let listener_env = unsafe { env.unsafe_clone() };
    report(&mut env, || {
        let mut listener = JavaListener { env: listener_env, target: &listener };
        Some(archive::compress_7z(
            &PathBuf::from(output?),
            &pairs,
            password.as_deref(),
            bzip2 != 0,
            level.max(1) as u32,
            &mut listener,
        ))
    })
}

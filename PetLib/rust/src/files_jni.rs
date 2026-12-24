//! JNI entry points of `com.movtery.petlib.NativeFiles`. Failures return null or
//! false; the Java side then uses its own implementation.

use crate::files;
use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jstring};
use jni::JNIEnv;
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

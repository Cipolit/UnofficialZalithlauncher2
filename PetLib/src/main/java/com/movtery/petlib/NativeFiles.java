package com.movtery.petlib;

/**
 * Rust file helpers in libpetlib. Every method returns null or false when the
 * library is missing or the work failed, so callers keep a JVM fallback.
 */
public final class NativeFiles {
    private static final boolean available = load();

    private NativeFiles() {
    }

    private static boolean load() {
        try {
            System.loadLibrary("petlib");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String sha1(String path) {
        return available ? nativeSha1(path) : null;
    }

    /** @return "sha1:murmur2", CurseForge flavour of MurmurHash2 */
    public static String fingerprints(String path) {
        return available ? nativeFingerprints(path) : null;
    }

    /** Not cancellable once started. */
    public static boolean extract(String zipPath, String prefix, String outputDir) {
        return available && nativeExtract(zipPath, prefix, outputDir);
    }

    private static native String nativeSha1(String path);

    private static native String nativeFingerprints(String path);

    private static native boolean nativeExtract(String zipPath, String prefix, String outputDir);
}

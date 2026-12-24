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

    /** Progress and cancellation: returning false stops the work. */
    public interface Listener {
        boolean onEntry(String name);

        boolean onBytes(int count);
    }

    public static boolean isAvailable() {
        return available;
    }

    /** Only when {@link #isAvailable()}. @return null on success, else the error */
    public static String untarXz(java.io.InputStream input, String outputDir, Listener listener) {
        return nativeUntarXz(input, outputDir, listener);
    }

    /** @return null on success, else the error */
    public static String extract7z(String path, String outputDir, String password, Listener listener) {
        return available ? nativeExtract7z(path, outputDir, password, listener) : "unavailable";
    }

    /**
     * Only when {@link #isAvailable()}.
     *
     * @param items pairs of disk path (empty for a directory) and entry name
     * @return null on success, else the error
     */
    public static String compress7z(String output, String[] items, String password,
                                    boolean bzip2, int level, Listener listener) {
        return nativeCompress7z(output, items, password, bzip2, level, listener);
    }

    private static native String nativeUntarXz(java.io.InputStream input, String outputDir, Listener listener);

    private static native String nativeExtract7z(String path, String outputDir, String password, Listener listener);

    private static native String nativeCompress7z(String output, String[] items, String password,
                                                  boolean bzip2, int level, Listener listener);

    private static native String nativeSha1(String path);

    private static native String nativeFingerprints(String path);

    private static native boolean nativeExtract(String zipPath, String prefix, String outputDir);
}

-keepclasseswithmembernames class com.movtery.petlib.** {
    native <methods>;
}
# called from Rust by name
-keepclassmembers class * implements com.movtery.petlib.NativeFiles$Listener {
    boolean onEntry(java.lang.String);
    boolean onBytes(int);
}

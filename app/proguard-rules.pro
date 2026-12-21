# Keep Kotlin metadata and coroutines intact under R8
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn kotlinx.coroutines.**

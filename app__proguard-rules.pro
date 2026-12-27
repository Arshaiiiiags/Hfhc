-keepattributes *Annotation*, Signature
-keep class com.dayora.app.data.local.** { *; }
-keep class com.dayora.app.core.backup.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-dontwarn kotlin.reflect.**

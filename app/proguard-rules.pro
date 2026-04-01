-keepattributes *Annotation*
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-keep class com.caelora.app.data.model.** { *; }
-keep class com.caelora.app.data.remote.ai.models.** { *; }

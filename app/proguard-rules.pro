# Preserve Kotlin Serialization runtime metadata and Note models
-keepattributes *Annotation*,InnerClasses,Signature
-keep class kotlinx.serialization.json.** { *; }
-keepclassmembers class com.notedpad.app.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.notedpad.app.data.model.** { *; }
-keep class com.kyant.backdrop.** { *; }

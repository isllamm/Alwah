# Proguard rules for Hafiz Quran app
-keepattributes *Annotation*
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class com.hafiz.quran.domain.model.** { *; }
-keep,includedescriptorclasses class com.hafiz.quran.domain.model.**$$serializer { *; }

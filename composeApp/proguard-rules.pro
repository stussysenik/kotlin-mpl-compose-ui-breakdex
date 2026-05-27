# SQLDelight generated code
-keep class com.breakdex.db.** { *; }

# Kotlinx serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.breakdex.**$$serializer { *; }
-keepclassmembers class com.breakdex.** { *** Companion; }
-keepclasseswithmembers class com.breakdex.** { kotlinx.serialization.KSerializer serializer(...); }

# Ktor
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# Compose - minimum rules
-dontwarn androidx.compose.**

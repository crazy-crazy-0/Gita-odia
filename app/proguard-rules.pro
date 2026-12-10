# kotlinx.serialization keeps its generated serializers via annotations.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.hex.gitaodia.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.hex.gitaodia.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}

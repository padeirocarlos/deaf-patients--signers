# Keep kotlinx.serialization generated serializers for the card model.
-keepclassmembers class org.pontedesinais.content.** {
    *** Companion;
}
-keepclasseswithmembers class org.pontedesinais.content.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class org.pontedesinais.content.**$$serializer { *; }

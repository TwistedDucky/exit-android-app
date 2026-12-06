# Keep kotlinx.serialization annotations and attributes
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep @Serializable DTOs and models
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}
-keepclassmembers class * {
    *** Companion;
}
-keepclassmembers class * {
    *** $serializer;
}
-keepclassmembers class * implements kotlinx.serialization.KSerializer {
    *** INSTANCE;
}

-keep class com.exitcreations.exit.core.model.** { *; }

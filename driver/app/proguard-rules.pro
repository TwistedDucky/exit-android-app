# Driver App ProGuard / R8 Rules

# Keep kotlinx.serialization annotations and attributes
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Keep @Serializable classes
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

# Keep driver app entry points
-keep class com.exitcreations.exit.driver.MainActivity { *; }
-keep class com.exitcreations.exit.driver.ExitDriverApplication { *; }

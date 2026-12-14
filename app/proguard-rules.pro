# Strict R8 / ProGuard obfuscation & hardening rules for XENO MODZZ

-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'x.o'
-overloadaggressively

# Keep Retrofit service interfaces and HTTP annotations
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_snuff.IgnoreJRERequirement
-dontwarn javax.annotation.**

# Keep Moshi generated adapters and DTOs
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class **JsonAdapter { *; }
-keepclassmembers class com.example.network.** { *; }

# Keep OkHttp / Kotlin Coroutines
-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Strip verbose debug & info logs in release APK
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

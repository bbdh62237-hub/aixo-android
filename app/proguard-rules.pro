-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class com.aixo.assistant.service.** { *; }
-keep class com.aixo.assistant.widget.** { *; }
-dontwarn okio.**
-dontwarn javax.annotation.**
-keep class androidx.core.content.FileProvider { *; }
-keep class rikka.shizuku.** { *; }
-keep interface rikka.shizuku.** { *; }
-keep class * extends android.os.Binder { *; }
-keep class * implements android.os.IInterface { *; }
-keep class com.aixo.assistant.accessibility.IShizukuRebinder** { *; }
-keep class com.aixo.assistant.accessibility.ShizukuRebinderUserService {
    <init>();
    <init>(android.content.Context);
    *;
}
-keep class ai.onnxruntime.** { *; }
-dontwarn ai.onnxruntime.**

# ==========================================
# 1. ОБЩИЕ ПРАВИЛА И АТРИБУТЫ (ДЛЯ R8 И APPMETRICA CRASH REPORTING)
# ==========================================
-keepattributes Exceptions, Signature, InnerClasses, EnclosingMethod, Deprecated
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, *Annotation*
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

# Опционально: вырезаем Log.d и Log.v в релизе
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# ==========================================
# 2. ROOM DATABASE И ДОМЕННЫЕ МОДЕЛИ
# ==========================================
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

-keepclassmembers enum ru.embtlab.smartprice.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

-keep class ru.embtlab.smartprice.BuildConfig { *; }

# ==========================================
# 3. HILT / DAGGER
# ==========================================
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keepnames class * extends androidx.lifecycle.ViewModel

# ==========================================
# 4. ML KIT TEXT RECOGNITION И CAMERAX
# ==========================================
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# ==========================================
# 5. YANDEX MOBILE ADS И APPMETRICA
# ==========================================
-keep class com.yandex.mobile.ads.** { *; }
-dontwarn com.yandex.mobile.ads.**
-keep class com.yandex.div.** { *; }
-dontwarn com.yandex.div.**
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keep class io.appmetrica.analytics.** { *; }
-dontwarn io.appmetrica.analytics.**
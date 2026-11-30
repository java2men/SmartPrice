# ==========================================
# 1. ОБЩИЕ ПРАВИЛА И АТРИБУТЫ
# ==========================================
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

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
# 5. YANDEX MOBILE ADS (РСЯ) И MYTRACKER
# ==========================================
-keep class com.yandex.mobile.ads.** { *; }
-dontwarn com.yandex.mobile.ads.**

-keep class com.my.tracker.** { *; }
-dontwarn com.my.tracker.**

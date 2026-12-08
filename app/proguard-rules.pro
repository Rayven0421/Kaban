# ProGuard rules for Kaban

# Room Database
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.**
-keep class com.aetherbyte.kaban.data.local.entity.** { *; }
-keep class com.aetherbyte.kaban.data.local.projection.** { *; }
-keep class com.aetherbyte.kaban.data.local.dao.** { *; }
-keep class com.aetherbyte.kaban.data.local.KabanDatabase { *; }

# Hilt & Dagger
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class dagger.hilt.android.internal.managers.** { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep class com.aetherbyte.kaban.KabanApp { *; }
-keep class com.aetherbyte.kaban.MainActivity { *; }

# Kotlinx Serialization & Data Models
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,allowobfuscation @kotlinx.serialization.Serializable class *
-keep class com.aetherbyte.kaban.data.backup.** { *; }
-keep class com.aetherbyte.kaban.domain.model.** { *; }

# Coroutines
-keepattributes InnerClasses,Signature,EnclosingMethod
-dontwarn kotlinx.coroutines.**

# Proguard & R8 rules for Kharismart POS Mobile

# --- Kotlin & Coroutines ---
-dontwarn kotlinx.coroutines.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class * extends kotlinx.coroutines.internal.MainDispatcherFactory {
    public <init>();
}

# --- Room Database ---
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class * extends androidx.room.TypeConverter
-dontwarn androidx.room.paging.**

# --- Kharismart Domain Models & Entities ---
-keep class com.tokokharisma.kharismart.domain.model.** { *; }
-keep class com.tokokharisma.kharismart.data.local.entity.** { *; }
-keep class com.tokokharisma.kharismart.data.local.dao.** { *; }

# --- Coil Image Loading ---
-keep class coil.** { *; }
-dontwarn coil.**

# --- DataStore Preferences ---
-keepclassmembers class * extends androidx.datastore.preferences.core.Preferences {
    *;
}
-dontwarn androidx.datastore.**

# --- CameraX & ML Kit Vision Barcode ---
-keep class com.google.mlkit.vision.barcode.** { *; }
-keep class com.google.android.gms.vision.** { *; }
-dontwarn androidx.camera.**
-dontwarn com.google.mlkit.**

# --- Compose & Material 3 ---
-dontwarn androidx.compose.**
-keep class androidx.compose.material3.** { *; }

# --- Security & Crypto ---
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

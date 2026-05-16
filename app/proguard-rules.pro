# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in ${sdk.dir}/tools/proguard/proguard-android.txt

# Keep model classes for Firestore serialization
-keep class com.propertize.app.domain.model.** { *; }
-keep class com.propertize.app.data.model.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }
-keep class * implements dagger.hilt.internal.GeneratedComponent { *; }

# Keep Hilt navigation composables
-keep class * extends androidx.hilt.navigation.compose.HiltViewModelFactory { *; }

# Keep Firebase classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Keep Google Maps classes
-keep class com.google.maps.android.** { *; }
-keep class com.google.android.gms.maps.** { *; }

# Keep Compose classes
-keep class androidx.compose.** { *; }

# Keep Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep DataStore classes
-keep class androidx.datastore.** { *; }

# Keep Coil classes
-keep class coil.** { *; }

# Keep enum values used in Firestore
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep parcelable classes
-keepclassmembers class * implements android.os.Parcelable {
    static ** CREATOR;
}

# Keep Kotlin metadata
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-keep class kotlin.Metadata { *; }

# Suppress warnings for non-critical missing classes
-dontwarn com.google.firebase.firestore.**
-dontwarn com.google.android.gms.maps.**
-dontwarn org.intellij.lang.annotations.**
-dontwarn org.jetbrains.annotations.**

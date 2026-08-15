# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Room entity classes
-keep class com.stealthnotes.data.local.entity.** { *; }

# Room
-dontwarn androidx.room.**

# Compose
-dontwarn androidx.compose.**

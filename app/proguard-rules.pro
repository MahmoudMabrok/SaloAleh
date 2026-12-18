# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable

# Play Billing
-keep class com.android.vending.billing.** { *; }

# Kotlin / coroutines (R8 full mode)
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keepclassmembers class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.**

# kotlinx.serialization (JSON in Settings, Firebase DTOs, crash reports)
-keepclasseswithmembers class **$$serializer { *; }
-keep,includedescriptorclasses class **$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-if class **$Companion
-keepclassmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keep @kotlinx.serialization.Serializable class * { *; }

# Enum entries (wire parsers, coach phases, Rajab wird ids)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Koin / ViewModels constructed by class
-keep class tools.mo3ta.salo.presentation.** { *; }
-keep class tools.mo3ta.salo.di.** { *; }

# GitLive Firebase (reflection on platform SDKs)
-keep class dev.gitlive.firebase.** { *; }
-dontwarn dev.gitlive.firebase.**

# Madinah mushaf reader (offline text renderer)
-keep class io.github.sherifshabans.mushaf.** { *; }
-dontwarn io.github.sherifshabans.mushaf.**

# Crash apology flow
-keep class tools.mo3ta.salo.crash.** { *; }
-keep class tools.mo3ta.salo.CrashActivity { *; }

# Release-smoke instrumented / UiAutomator (androidTest shares this rules file when minified)
-keep class androidx.test.** { *; }
-keep class androidx.test.uiautomator.** { *; }
-keep class org.junit.** { *; }
-keep @org.junit.runner.RunWith class * { *; }
-keepclassmembers class * {
    @org.junit.Test <methods>;
}
-keep class tools.mo3ta.salo.smoke.** { *; }
# Used only when isMinifyEnabled = true in app/build.gradle.kts.
# Angus Mail finds its protocol providers by reflection, so keep them.
-keep class org.eclipse.angus.mail.** { *; }
-keep class jakarta.mail.** { *; }
-keep class org.eclipse.angus.activation.** { *; }
-keep class jakarta.activation.** { *; }
-dontwarn java.awt.**
-dontwarn javax.security.sasl.**
-dontwarn org.ietf.jgss.**

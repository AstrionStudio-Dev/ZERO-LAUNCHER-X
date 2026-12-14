plugins {
    id("com.android.application") version "8.5.2" apply false
    kotlin("jvm") version "2.0.20" apply false
    kotlin("android") version "2.0.20" apply false
    kotlin("plugin.serialization") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
    // Paparazzi remains an optional local screenshot tool; it is not needed for the Android APK build.
    // Fat jar with a relocated ASM for the CS host agent (Fabric refuses a second, unrelocated ASM on the classpath).
    id("com.gradleup.shadow") version "8.3.6" apply false
}

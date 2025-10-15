plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinxSerialization)
}

group = "me.user"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    val hostOs = System.getProperty("os.name")
    val isArm64 = System.getProperty("os.arch") == "aarch64"
    val isMingwX64 = hostOs.startsWith("Windows")
    val targetName = "nativeCli"
    val nativeTarget = when {
        hostOs == "Mac OS X" && isArm64 -> macosArm64(targetName)
        hostOs == "Mac OS X" && !isArm64 -> macosX64(targetName)
        hostOs == "Linux" && isArm64 -> linuxArm64(targetName)
        hostOs == "Linux" && !isArm64 -> linuxX64(targetName)
        isMingwX64 -> mingwX64(targetName)
        else -> throw GradleException("Host OS is not supported in Kotlin/Native.")
    }

    nativeTarget.apply {
        binaries {
            executable {
                entryPoint = "main"
            }
        }
    }

    sourceSets {
        nativeMain {
            dependencies {
                implementation(libs.clikt)
                implementation(libs.kotlinxSerializationJson)
                implementation(libs.ktorClientCurl)
                implementation(libs.ktorClientContentNegotiation)
                implementation(libs.ktorSerializationJson)
                implementation(libs.mordantCoroutines)
            }
        }
    }
}

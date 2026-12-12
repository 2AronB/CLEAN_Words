import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing is read from a properties file kept OUTSIDE the repo, never
// committed. Location, first match wins:
//   1. Gradle property  -PcleanWordsSigning=<path>  (or in ~/.gradle/gradle.properties)
//   2. Environment variable  CLEAN_WORDS_SIGNING=<path>
//   3. <user home>/.clean-signing/clean-words.properties
// The file holds storeFile, storePassword, keyAlias and keyPassword.
// See docs/RELEASE.md. Without the file, assembleRelease still builds a
// shrunk but unsigned APK (app-release-unsigned.apk).
val releaseSigningFile: File = File(
    findProperty("cleanWordsSigning")?.toString()
        ?: System.getenv("CLEAN_WORDS_SIGNING")
        ?: File(System.getProperty("user.home"), ".clean-signing/clean-words.properties").path
)
val releaseSigning: Properties? = if (releaseSigningFile.isFile) {
    val loaded = Properties()
    releaseSigningFile.inputStream().use { stream -> loaded.load(stream) }
    loaded
} else null

android {
    namespace = "dev.clean.words"
    compileSdk = 36
    defaultConfig {
        applicationId = "dev.clean.words"
        minSdk = 26
        targetSdk = 36
        versionCode = 23
        versionName = "0.11.3-wordle-fit"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        val props = releaseSigning
        if (props != null) {
            create("release") {
                fun required(key: String): String = props.getProperty(key)?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: throw GradleException("$key is missing in release signing file $releaseSigningFile")
                val store = File(required("storeFile"))
                storeFile = if (store.isAbsolute) store else File(releaseSigningFile.absoluteFile.parentFile, store.path)
                storePassword = required("storePassword")
                keyAlias = required("keyAlias")
                keyPassword = required("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint { abortOnError = true }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.02.01"))
    implementation("androidx.activity:activity-compose:1.12.4")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
}

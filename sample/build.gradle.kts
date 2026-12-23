plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.backgroundkit.sample"
    compileSdk = 35
    defaultConfig {
        minSdk = 21
        targetSdk = 35
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    if (providers.gradleProperty("kitSource").orNull == "legacy") {
        // 旧库没有渐变描边，旧版对照只运行双方共用的验收样例。
        sourceSets["debug"].res.setSrcDirs(emptyList<String>())
        sourceSets["testDebug"].java.setSrcDirs(emptyList<String>())
    }
    testOptions.unitTests.isIncludeAndroidResources = true
}

kotlin { jvmToolchain(17) }

dependencies {
    when (providers.gradleProperty("kitSource").orNull) {
        "aar" -> implementation(files("../library/build/outputs/aar/library-release.aar"))
        "legacy" -> implementation(files(providers.gradleProperty("legacyAar").get()))
        else -> implementation(project(":library"))
    }
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
}

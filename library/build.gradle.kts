plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    `maven-publish`
}

android {
    namespace = "com.noober.background"
    compileSdk = 35
    defaultConfig {
        minSdk = 21
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions.unitTests.isIncludeAndroidResources = true
    publishing {
        singleVariant("release") { withSourcesJar() }
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    api("androidx.appcompat:appcompat:1.6.1")
    api("androidx.constraintlayout:constraintlayout:2.1.4")
}

val licenseFiles = rootProject.files("LICENSE", "NOTICE")
tasks.withType<Zip>().configureEach {
    if (name == "bundleReleaseAar" || name == "sourceReleaseJar") {
        into("META-INF") { from(licenseFiles) }
    }
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.github.cybkw"
            artifactId = "android-background-kit"
            version = providers.gradleProperty("kitVersion").getOrElse("v0.1.0")
            pom {
                name.set("Android Background Kit")
                description.set("AndroidX library for XML drawables, gradients, rounded corners, strokes, and state selectors.")
                url.set("https://github.com/cybkw/android-background-kit")
                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0")
                    }
                }
            }
        }
    }
}

// AGP registers the release software component after project evaluation.
afterEvaluate {
    publishing.publications.named<MavenPublication>("release") {
        from(components["release"])
    }
}

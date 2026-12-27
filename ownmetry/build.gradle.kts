import java.util.Properties

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("maven-publish")
}

val versionName: String = rootProject.findProperty("version") as String? ?: "0.1.0"

android {
    namespace = "com.ownmetry.sdk"
    compileSdk = 34

    defaultConfig {
        minSdk = 21
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    publishing {
        singleVariant("release")
    }
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.ownmetry"
                artifactId = "ownmetry-android"
                version = versionName
                pom {
                    name.set("Ownmetry Android SDK")
                    description.set("Analítica autoalojada para apps Android (ownmetry.com)")
                    url.set("https://ownmetry.com")
                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }
                    developers {
                        developer {
                            name.set("Ownmetry")
                            url.set("https://ownmetry.com")
                        }
                    }
                }
            }
        }
    }
}

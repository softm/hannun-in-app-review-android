plugins {
    id("com.android.library") version "9.4.1"
    id("maven-publish")
}

group = "com.github.softm"
version = "1.0.0"

android {
    namespace = "softm.hannun.review"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    api("com.google.android.play:review:2.0.2")
    testImplementation("junit:junit:4.13.2")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                groupId = project.group.toString()
                artifactId = "hannun-in-app-review-android"
                version = project.version.toString()
                from(components["release"])
            }
        }
    }
}


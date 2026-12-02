import java.util.Properties

plugins {
    id("com.android.application")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

android {
    namespace = "dev.movies101.tv"
    compileSdk = 34

    defaultConfig {
        applicationId = "dev.movies101.tv"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
        buildConfigField(
            "String",
            "DEFAULT_START_URL",
            "\"https://101movies.pages.dev/\""
        )
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        create("tv") {
            storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("tv")
        }
        debug {
            signingConfig = signingConfigs.getByName("tv")
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    // These metadata files are written into META-INF after signing and break
    // install on Android 6–8, which is what many Xiaomi TVs still run.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*"
            )
        }
    }
}

// AGP appends unsigned META-INF metadata after signing. Android 6–8 (common on
// Xiaomi TVs) rejects those entries, so strip them and sign again.
afterEvaluate {
tasks.named("packageRelease").configure {
    doLast {
        val apk = layout.buildDirectory.file("outputs/apk/release/app-release.apk").get().asFile
        val stripped = File(apk.parentFile, "app-release-stripped.apk")
        val aligned = File(apk.parentFile, "app-release-aligned.apk")
        val buildTools = android.sdkDirectory.resolve("build-tools").listFiles()
            ?.filter { it.isDirectory }
            ?.maxByOrNull { it.name }
            ?: error("Android build-tools not found under ${android.sdkDirectory}")

        stripped.delete()
        exec {
            commandLine(
                "python3",
                "-c",
                """
                import sys, zipfile
                src, dst = sys.argv[1], sys.argv[2]
                drop = {
                    "META-INF/com/android/build/gradle/app-metadata.properties",
                    "META-INF/version-control-info.textproto",
                }
                with zipfile.ZipFile(src, "r") as zin, zipfile.ZipFile(dst, "w") as zout:
                    for item in zin.infolist():
                        if item.filename in drop:
                            continue
                        zout.writestr(item, zin.read(item.filename))
                """.trimIndent(),
                apk.absolutePath,
                stripped.absolutePath
            )
        }
        aligned.delete()
        exec {
            commandLine(
                buildTools.resolve("zipalign").absolutePath,
                "-f",
                "4",
                stripped.absolutePath,
                aligned.absolutePath
            )
        }
        apk.delete()
        exec {
            commandLine(
                buildTools.resolve("apksigner").absolutePath,
                "sign",
                "--ks",
                rootProject.file(keystoreProperties.getProperty("storeFile")).absolutePath,
                "--ks-pass",
                "pass:${keystoreProperties.getProperty("storePassword")}",
                "--key-pass",
                "pass:${keystoreProperties.getProperty("keyPassword")}",
                "--ks-key-alias",
                keystoreProperties.getProperty("keyAlias"),
                "--out",
                apk.absolutePath,
                aligned.absolutePath
            )
        }
        stripped.delete()
        aligned.delete()
        apk.copyTo(rootProject.file("101Movies-xiaomi-tv.apk"), overwrite = true)
    }
}
}

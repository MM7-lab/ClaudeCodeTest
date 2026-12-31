plugins {
    id("com.android.application")
}

// The ledger UI is the same web app that lives in docs/ledger; it is copied into the APK at build time.
val webDir = rootProject.file("../docs/ledger")
val webAssets = layout.buildDirectory.dir("generated/web-assets")
val copyWeb = tasks.register<Copy>("copyWeb") {
    from(webDir) { exclude("sw.js") }
    into(webAssets.map { it.dir("www") })
}

android {
    namespace = "hk.mm7.ledger"
    compileSdk = 35

    defaultConfig {
        applicationId = "hk.mm7.ledger"
        minSdk = 29
        targetSdk = 34
        val run = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionCode = run
        versionName = "1.0.$run"
    }

    // 簽署金鑰唔放喺 repo：而家用 Android 預設嘅 debug 金鑰（每次打包可能唔同）。

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    sourceSets["main"].assets.srcDir(webAssets)

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

tasks.named("preBuild") { dependsOn(copyWeb) }

dependencies {
    testImplementation("junit:junit:4.13.2")
}

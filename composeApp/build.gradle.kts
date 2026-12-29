import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm()

    js {
        browser {
            commonWebpackConfig {
                outputFileName = "kubikora.js"
            }
        }
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "kubikora.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.material3)
            implementation(compose.ui)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }

        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
        }

        wasmJsMain.dependencies {
            implementation(libs.kotlinx.browser)
        }
    }
}

android {
    namespace = "se.sojo.kubikora"
    compileSdk = libs.versions.app.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "se.sojo.kubikora"
        minSdk = libs.versions.app.minSdk.get().toInt()
        targetSdk = libs.versions.app.targetSdk.get().toInt()
        versionCode = libs.versions.app.versionCode.get().toInt()
        versionName = libs.versions.app.versionName.get()
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

compose.desktop {
    application {
        mainClass = "se.sojo.kubikora.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb)

            packageName = "Kubikora"
            packageVersion = "1.0.0"
            description = "A ten-level Kotlin Multiplatform falling-block puzzle"
            vendor = "SOJO.se"

            macOS {
                iconFile.set(project.file("src/commonMain/composeResources/drawable/kubikora.icns"))
                dockName = "SOJO.se"
                bundleID = "se.sojo.kubikora"

                // Signing and notarization are opt-in via environment variables so
                // no certificate names or Apple credentials are stored in the repo.
                val signingIdentity = providers.environmentVariable("KUBIKORA_MACOS_SIGNING_IDENTITY").orNull
                signing {
                    sign.set(!signingIdentity.isNullOrBlank())
                    if (!signingIdentity.isNullOrBlank()) {
                        identity.set(signingIdentity)
                    }
                }

                val notarizationAppleId = providers.environmentVariable("KUBIKORA_NOTARIZATION_APPLE_ID").orNull
                val notarizationPassword = providers.environmentVariable("KUBIKORA_NOTARIZATION_PASSWORD").orNull
                val notarizationTeamId = providers.environmentVariable("KUBIKORA_NOTARIZATION_TEAM_ID").orNull
                if (
                    !notarizationAppleId.isNullOrBlank() &&
                    !notarizationPassword.isNullOrBlank() &&
                    !notarizationTeamId.isNullOrBlank()
                ) {
                    notarization {
                        appleID.set(notarizationAppleId)
                        password.set(notarizationPassword)
                        teamID.set(notarizationTeamId)
                    }
                }
            }

            windows {
                iconFile.set(project.file("src/commonMain/composeResources/drawable/kubikora.ico"))
                shortcut = true
                dirChooser = true
                menu = true
                menuGroup = "SOJO.se"
            }
            linux {
                iconFile.set(project.file("src/commonMain/composeResources/drawable/kubikora.png"))
                debMaintainer = "SOJO.se"
                menuGroup = "SOJO.se"
                shortcut = true
            }
        }
    }
}

val pwaOverlayDir = rootProject.layout.projectDirectory.dir("pwa")
val pwaDistDir = layout.buildDirectory.dir("dist/pwa")

val preparePwaDistribution by tasks.registering(Sync::class) {
    group = "distribution"
    description = "Assembles the Kubikora web build with the PWA overlay for sojo.se."
    dependsOn("jsBrowserDistribution")
    from(layout.buildDirectory.dir("dist/js/productionExecutable")) {
        // The webpack bundle loads the content-hashed Skiko Wasm asset; the
        // duplicate skiko.wasm copy is only a fallback and would double the
        // offline cache size.
        exclude("index.html", "**/*.map", "skiko.wasm")
    }
    from(pwaOverlayDir)
    into(pwaDistDir)
}

val pwaDistribution by tasks.registering(Exec::class) {
    group = "distribution"
    description = "Builds the installable Kubikora PWA for https://sojo.se/pwa/kubikora/."
    dependsOn(preparePwaDistribution)
    val scriptFile = rootProject.layout.projectDirectory.file("tools/prepare_pwa.py").asFile
    val outputDir = layout.buildDirectory.dir("dist/pwa").get().asFile
    val pythonExecutable = if (System.getProperty("os.name").lowercase().contains("win")) "python" else "python3"
    workingDir(rootProject.projectDir)
    commandLine(pythonExecutable, scriptFile.absolutePath, outputDir.absolutePath)
}

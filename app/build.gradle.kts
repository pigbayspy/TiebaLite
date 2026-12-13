import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.compose.compiler)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.wire)
}

apply(from = rootProject.file("gradle/versioning.gradle.kts"))

val isCI: String? = System.getenv("CI")
val isSelfBuild = isCI.isNullOrEmpty() || !isCI.equals("true", ignoreCase = true)
val applicationVersionCode = extensions.extraProperties["applicationVersionCode"] as Int
val applicationVersionName = extensions.extraProperties["applicationVersionName"] as String

val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

wire {
    sourcePath {
        srcDir("src/main/protos")
    }

    kotlin {
        android = true
    }
}

android {
    compileSdk = 36
    defaultConfig {
        applicationId = "com.huanchengfly.tieba.post"
        minSdk = 21
        //noinspection OldTargetApi
        targetSdk = 36
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
        versionCode = applicationVersionCode
        versionName = applicationVersionName
        vectorDrawables {
            useSupportLibrary = true
        }
        manifestPlaceholders["is_self_build"] = "$isSelfBuild"

        // GitHub Actions 注入的环境变量
        val ciServer = providers.environmentVariable("GITHUB_SERVER_URL").orNull
        val ciRepo   = providers.environmentVariable("GITHUB_REPOSITORY").orNull

        // 读取本地 git remote.origin.url（Configuration Cache 友好）
        val localRaw = providers.exec {
            commandLine("git", "config", "--get", "remote.origin.url")
            isIgnoreExitValue = true   // 没有 origin 时不中断构建
        }.standardOutput.asText.get().trim()

        // 把各种 git remote 形式统一规范化为 https 网页地址（去掉 .git）
        fun normalize(raw: String?): String {
            if (raw.isNullOrBlank()) return ""
            val u = raw.trim()
            val converted: String = when {
                // 已是 http(s)：直接使用
                u.startsWith("http://") || u.startsWith("https://") -> u
                // ssh://[user@]host/path
                u.startsWith("ssh://") -> Regex("^ssh://(?:[^@/]+@)?([^/]+)/(.+)$")
                    .find(u)
                    ?.let { "https://${it.groupValues[1]}/${it.groupValues[2]}" }
                    ?: u
                // git://host/path
                u.startsWith("git://") -> Regex("^git://([^/]+)/(.+)$")
                    .find(u)
                    ?.let { "https://${it.groupValues[1]}/${it.groupValues[2]}" }
                    ?: u
                // SCP 风格：[user@]host:path，例如 git@github.com:pigbayspy/TiebaLite.git
                else -> Regex("^(?:[^@/]+@)?([^:/]+):(.+)$")
                    .find(u)
                    ?.let { "https://${it.groupValues[1]}/${it.groupValues[2]}" }
                    ?: u
            }
            return converted.removeSuffix(".git")
        }

        // 组装最终值：CI 优先，本地兜底
        val gitRemoteUrl: String = if (!ciServer.isNullOrBlank() && !ciRepo.isNullOrBlank()) {
            "$ciServer/$ciRepo"
        } else {
            normalize(localRaw).ifBlank { "unknown" } // 兜底，避免生成空字符串
        }

        val repoSlug: String = if (!ciRepo.isNullOrBlank()) {
            ciRepo
        } else {
            Regex("""^https?://github\.com/([^/]+)/([^/]+?)(?:\.git)?/?$""")
                .find(gitRemoteUrl)
                ?.let { "${it.groupValues[1]}/${it.groupValues[2]}" }
                ?: "unknown/unknown"   // 兜底
        }

        // 写入 BuildConfig
        val escaped = gitRemoteUrl
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        buildConfigField("String", "GIT_REMOTE_URL", "\"$escaped\"")
        buildConfigField("String", "GITHUB_REPO", "\"$repoSlug\"")
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeCompiler {
        enableStrongSkippingMode = true
        includeSourceInformation = false
    }
    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("app/tblite_debug.jks")
            storePassword = "tiebalite"
            keyAlias = "tiebalite"
            keyPassword = "tiebalite"
        }
        val keystoreFile = keystoreProperties.getProperty("keystore.file")
        if (!keystoreFile.isNullOrBlank()) {
            create("release") {
                storeFile = file(File(rootDir, keystoreFile))
                storePassword = keystoreProperties.getProperty("keystore.password")
                keyAlias = keystoreProperties.getProperty("keystore.key.alias")
                keyPassword = keystoreProperties.getProperty("keystore.key.password")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = true
            }
        }
    }
    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            if (signingConfigs.any { it.name == "release" }) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            isDebuggable = false
            isJniDebuggable = false
            multiDexEnabled = true
        }
    }
    compileOptions {
        targetCompatibility = JavaVersion.VERSION_11
        sourceCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
        freeCompilerArgs += listOf(
            "-P",
            "plugin:androidx.compose.compiler.plugins.kotlin:reportsDestination=" + project.buildDir.absolutePath + "/compose_metrics"
        )
        freeCompilerArgs += listOf(
            "-P",
            "plugin:androidx.compose.compiler.plugins.kotlin:metricsDestination=" + project.buildDir.absolutePath + "/compose_metrics"
        )
        freeCompilerArgs += listOf(
            "-P", "plugin:androidx.compose.compiler.plugins.kotlin:stabilityConfigurationPath=" +
                    project.rootDir.absolutePath + "/compose_stability_configuration.txt"
        )
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "DebugProbesKt.bin"
        }
    }
    namespace = "com.huanchengfly.tieba.post"
    applicationVariants.configureEach {
        kotlin.sourceSets {
            getByName(name) {
                kotlin.srcDir("build/generated/ksp/$name/kotlin")
            }
        }
    }
}

dependencies {
    implementation(libs.godaddy.colorpicker)

    implementation(libs.airbnb.lottie)
    implementation(libs.airbnb.lottiecompose)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.collections.immutable)

    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)

    implementation(libs.androidx.navigation.compose)

    api(libs.wire.runtime)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.accompanist.drawablepainter)
    implementation(libs.accompanist.placeholder.material)
    implementation(libs.accompanist.navigation.material)

    implementation(libs.sketch.core)
    implementation(libs.sketch.compose)
    implementation(libs.sketch.ext.compose)
    implementation(libs.sketch.gif)
    implementation(libs.sketch.okhttp)

    implementation(libs.zoomimage)

    implementation(platform(libs.compose.bom))

    runtimeOnly(libs.compose.runtime.tracing)
    implementation(libs.compose.animation.base)
    implementation(libs.compose.animation.graphics)
    implementation(libs.compose.material.base)
    implementation(libs.compose.material.icons.core)
    // Optional - Add full set of material icons
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui.util)

    // Android Studio Preview support
    implementation(libs.compose.ui.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.compose.constraintlayout)

    implementation(libs.oaid)

    implementation(libs.kotlin.stdlib)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    //AndroidX
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.browser)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.palette)
    implementation(libs.androidx.window)
    implementation(libs.androidx.startup)

    //Glide
    implementation(libs.glide.core)
    ksp(libs.glide.ksp)
    implementation(libs.glide.okhttp.integration)

    implementation(libs.google.material)

    implementation(libs.okhttp.core)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.wire)

    implementation(libs.google.gson)
    implementation(libs.litepal)
    implementation(libs.jaredrummler.colorpicker)

    implementation(libs.xxpermissions)

    implementation(libs.ucrop)
}

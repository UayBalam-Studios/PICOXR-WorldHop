plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
}

// D27, D38: keys and settings from the git-ignored .env at the repo root (.env.example lists them): the first NAME= line,
// trimmed and unquoted, else the environment; an empty value counts as none. An empty key turns its feature off. Keys
// are compiled into the APK, so a build that leaves this machine needs a server in front.
val envLines: List<String> = rootProject.file(".env").takeIf { it.isFile }?.readLines()?.map { it.trim() }.orEmpty()

fun envValue(name: String): String =
    envLines.firstOrNull { it.startsWith("$name=") }
        ?.substringAfter('=')?.trim()?.removeSurrounding("\"")?.takeIf { it.isNotEmpty() }
        ?: System.getenv(name).orEmpty()

/** [value] as a Java string literal for a BuildConfig field. */
fun javaString(value: String): String = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.uaybalam.globehop"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.uaybalam.globehop"
        minSdk = 35
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk { abiFilters.add("arm64-v8a") }
        // The fares and Things to do (D27, D31).
        buildConfigField("String", "SERPAPI_API_KEY", javaString(envValue("SERPAPI_API_KEY")))
        // Plan my trip (D38): Claude, and the prompt in PromptLayer; empty name and label mean ItineraryConfig's.
        buildConfigField("String", "ANTHROPIC_API_KEY", javaString(envValue("ANTHROPIC_API_KEY")))
        buildConfigField("String", "PROMPTLAYER_API_KEY", javaString(envValue("PROMPTLAYER_API_KEY")))
        buildConfigField("String", "PROMPTLAYER_PROMPT_NAME", javaString(envValue("PROMPTLAYER_PROMPT_NAME")))
        buildConfigField("String", "PROMPTLAYER_PROMPT_LABEL", javaString(envValue("PROMPTLAYER_PROMPT_LABEL")))
        // Chupi's chat (D50, C4): the same two keys, its own template; empty name and label mean ChupiChatConfig's.
        buildConfigField("String", "PROMPTLAYER_COMPANION_NAME", javaString(envValue("PROMPTLAYER_COMPANION_NAME")))
        buildConfigField("String", "PROMPTLAYER_COMPANION_LABEL", javaString(envValue("PROMPTLAYER_COMPANION_LABEL")))
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources {
        noCompress += listOf("jpg", "glb", "bundle", "ktx")
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.spatial.bom))
    implementation(libs.spatial.core)
    implementation(libs.spatial.ui.platform)
    implementation(libs.spatial.ui.foundation)
    implementation(libs.spatial.ui.design)
    implementation(libs.spatial.ui.sense)
    implementation(libs.spatial.ui.tracking)
    implementation(libs.androidx.ui.tooling)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appcompat)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.ui.tooling.preview)
}

configurations.all {
    resolutionStrategy {
        exclude("androidx.compose.ui", "ui")
        exclude("androidx.compose.ui", "ui-graphics")
        exclude("androidx.compose.ui", "ui-text")
        exclude("androidx.compose.foundation", "foundation")
    }
}

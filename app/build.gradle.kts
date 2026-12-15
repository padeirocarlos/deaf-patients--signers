plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "org.pontedesinais"
    compileSdk = 34

    defaultConfig {
        applicationId = "org.pontedesinais"
        minSdk = 26        // Android 8.0 — NFR-2
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Local video playback (FR-4). Media3 / ExoPlayer plays files bundled in assets.
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")

    // Cards are data, not code (constitution rule 7). kotlinx.serialization reads cards.json.
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    debugImplementation("androidx.compose.ui:ui-tooling")

    // Unit tests run on the build machine (JVM), so a broken card file fails the build (T002, FR-1).
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    testImplementation("com.networknt:json-schema-validator:1.5.1")
    testImplementation("androidx.compose.runtime:runtime:1.7.3")
}

// --- T002 / FR-1: one source of truth for content -------------------------
// The canonical cards live in /content. Copy them into the app's assets at build
// time so the tablet ships exactly what the team reviewed, with no stale duplicate.
val syncCardContent by tasks.registering(Copy::class) {
    description = "Copy content/cards.json and the schema into app assets."
    from(rootProject.file("content")) {
        include("cards.json", "card.schema.json")
    }
    into(layout.projectDirectory.dir("src/main/assets/content"))
}
// Copy any recorded sign-language videos too (none yet — see recording-guide.md).
val syncCardVideos by tasks.registering(Copy::class) {
    description = "Copy content/videos/*.mp4 into app assets, if any have been recorded."
    from(rootProject.file("content/videos"))
    into(layout.projectDirectory.dir("src/main/assets/videos"))
    include("*.mp4")
}
tasks.named("preBuild") {
    dependsOn(syncCardContent, syncCardVideos)
}

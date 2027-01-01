plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.smarthome.hume.feature.security"
    // (2026-11-19, BOM 2026.11.01 / Compose 1.13): compileSdk 37 -> 37.1 —
    // cung block AGP 9 nhu :app (minor SDK khong bieu dien duoc bang Int).
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("io.coil-kt.coil3:coil-compose:3.7.0")
    // ExoPlayer cho ClipOverlay (video ghi hinh that, khop version voi :app = 1.11.2)
    implementation("androidx.media3:media3-exoplayer:1.11.2")
    // FIX crash 2 (16:16:39, PID 31160): LivePlayerOverlay choi HLS (m3u8, go2rtc :1984)
    // nhung thieu artifact HLS -> DefaultMediaSourceFactory.createMediaSource load
    // reflectively androidx.media3.exoplayer.hls.HlsMediaSource$Factory va nem
    // ClassNotFoundException -> IllegalStateException tai SecurityScreen.kt:704.
    implementation("androidx.media3:media3-exoplayer-hls:1.11.2")
    implementation("androidx.media3:media3-ui:1.11.2")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation(project(":core:ui"))
    implementation(project(":core:data"))
    implementation(project(":core:model"))
    implementation(project(":core:datastore"))
}

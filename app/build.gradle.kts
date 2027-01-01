plugins {
    id("com.android.application")
    id("androidx.baselineprofile")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.smarthome.hume"
    // (2026-11-19, BOM 2026.11.01 / Compose 1.13): compileSdk 37 -> 37.1.
    // AGP 9: minor SDK chi bieu dien duoc qua block compileSdk — `compileSdk = 37`
    // (Int) khong co cho cho minor. May build can cai `platforms;android-37.1`.
    // targetSdk GIU 37 (chi nang compileSdk, khong doi hanh vi runtime).
    compileSdk {
        version = release(37) {
            // 37.2: backdrop 2.0.2 yeu cau compileSdk >= 37.2 (01/01/2027).
            minorApiLevel = 2
        }
    }
    defaultConfig {
        applicationId = "com.smarthome.hume"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }
    buildFeatures { compose = true }

    buildTypes {
        // Benchmark: ban sao cua release (minify + khong debuggable) nhung ky
        // bang debug key de Macrobenchmark cai duoc len may that ma khong can
        // keystore release (theo doc Macrobenchmark). Module :baselineprofile
        // nham toi variant nay qua testBuildType = "benchmark".
        // (2026-11-17, xoa theo fallback Batch 1) Gradle 9.7.1 + AGP 9.4.1
        // bao `baselineProfile.automaticGenerationDuringBuild` la unresolved
        // reference (build Dell gãy 17s ở dòng này) — đã xóa, không ảnh hưởng
        // đo frame time; profile vẫn sinh bằng task generateBenchmarkBaselineProfile.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            // R8 + rut gon tai nguyen: APK release nho hon dang ke va bo bot
            // lop khong dung (vi du phan icon Material chua kip go).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    // Montserrat qua Google Fonts (downloadable fonts) - khong can chep .ttf vao res/font.
    // KHONG ghim version: BOM quan ly artifact nay.
    // Pin cu 1.7.6 da bi go o Batch 1 vi no ep ui-text 1.7.6 chay cung
    // Compose 1.12.1 (khong tuong thich nhi phan).
    implementation("androidx.compose.ui:ui-text-google-fonts")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    // EncryptedSharedPreferences (Android Keystore) cho HA token.
    implementation("androidx.security:security-crypto:1.1.0")
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    implementation("io.coil-kt.coil3:coil-compose:3.7.0")
    // Coil 3: tai anh mang phai khai rieng artifact network (coil-core khong con tu tai).
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.7.0")
    // Liquid Glass navbar (Kyant0 Backdrop, user gui link 01/01): blur +
    // khuc xa lens + vibrancy cho phan tu noi (navbar), API 33+ khuc xa that.
    implementation("io.github.kyant0:backdrop:2.0.2")
    // Brief sang: worker 6:00 hang ngay + vi tri tho cho thoi tiet.
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("com.google.android.gms:play-services-location:21.4.0")
    implementation("androidx.media3:media3-exoplayer:1.11.2")
    implementation("androidx.media3:media3-ui:1.11.2")
    // Macrobenchmark can ProfilerInstaller >= 1.3 de chup/reset profile va
    // xoa shader cache khi do (theo doc Macrobenchmark).
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    // Baseline Profile sinh tu module :baselineprofile, dong goi vao APK
    // release (assets/dexopt/baseline.prof) de ART AOT-compile truoc.
    baselineProfile(project(":baselineprofile"))
    // M3E modules (nhanh feat/m3e-dashboard): UI + data tach theo Clean Architecture.
    implementation(project(":core:ui"))
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:network"))
    implementation(project(":core:datastore"))
    implementation(project(":feature:home"))
    implementation(project(":feature:energy"))
    implementation(project(":feature:security"))
    implementation(project(":feature:me"))
    implementation(project(":feature:auth"))
    debugImplementation("androidx.compose.ui:ui-tooling")
}

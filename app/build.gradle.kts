plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.kapt)
}

android {
    namespace = "com.gzk.mypro"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gzk.mypro"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"https://api.dev.example.com/\"")
            buildConfigField("String", "AI_BASE_URL", "\"http://192.168.31.254:8000/\"")
            buildConfigField("Boolean", "DEBUG_MODE", "true")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("String", "BASE_URL", "\"https://api.example.com/\"")
            buildConfigField("Boolean", "DEBUG_MODE", "false")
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // 现有的依赖
    implementation(libs.androidx.core.ktx)
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    // 网络库
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // 协程
    implementation(libs.kotlinx.coroutines.android)

    // 依赖注入
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // ViewModel 和 Lifecycle
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // 测试
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
//    implementation ("com.google.accompanist:accompanist-coil:2.5.0")
    implementation("io.coil-kt:coil-compose:2.4.0") // 使用最新版本号
    implementation("io.coil-kt:coil:2.4.0") // ImageView 加载

    // Media3 ExoPlayer（视频播放）
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")

    // Compose 媒体浏览库
    // Telephoto - 专为 Compose 设计的图片缩放库 (使用最新稳定版本)
    implementation("me.saket.telephoto:zoomable-image-coil:0.12.0")
    implementation("me.saket.telephoto:zoomable:0.12.0")
    
    // Accompanist Pager - 实现页面滑动
    implementation("com.google.accompanist:accompanist-pager:0.32.0")
    implementation("com.google.accompanist:accompanist-pager-indicators:0.32.0")
    
    // 保留 RecyclerView 以防需要
    implementation("androidx.recyclerview:recyclerview:1.3.2")


    // 日志
//    implementation("com.jakewharton.timber:timber:5.0.1")
    implementation(libs.timber)

    implementation ("androidx.datastore:datastore-preferences:1.0.0")
//    // 如果需要协程支持
//    implementation ("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.4")

//    implementation("com.google.accompanist:accompanist-swiperefresh:0.32.0")

    implementation ("androidx.compose.material3:material3:1.3.1") // 请使用最新稳定版本
    implementation ("androidx.compose.material3:material3-window-size-class:1.3.1") // 可选，用于适配不同屏幕

    implementation("androidx.compose.material:material:1.6.0")
    implementation("androidx.compose.material:material-icons-extended:1.6.0")

    implementation("com.google.accompanist:accompanist-swiperefresh:0.32.0")


    // Room核心库
    implementation("androidx.room:room-runtime:2.6.1")
    // Room编译器（生成代码用）
    kapt("androidx.room:room-compiler:2.6.1")
    // Kotlin扩展
    implementation("androidx.room:room-ktx:2.6.1")
    // 协程支持
//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

}

kapt {
    correctErrorTypes = true
}
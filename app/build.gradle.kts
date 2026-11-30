plugins {
    id("com.android.application")
}

// Khóa ký chỉ có khi build trên GitHub Actions với đủ secrets (xem HUONG_DAN_GOOGLE_PLAY.md).
val keystorePath: String? = System.getenv("KEYSTORE_PATH")

// ID quảng cáo thử nghiệm do Google công bố. Bản debug luôn dùng ID này để bạn không bao giờ
// vô tình bấm vào quảng cáo thật của chính mình (có thể bị AdMob khóa tài khoản).
val testAdmobAppId = "ca-app-pub-3940256099942544~3347511713"
val testAppOpenUnitId = "ca-app-pub-3940256099942544/9257395921"

fun envOr(name: String, fallback: String): String =
    System.getenv(name)?.takeIf { it.isNotBlank() } ?: fallback

android {
    namespace = "vn.dongho.app"
    compileSdk = 36

    defaultConfig {
        // Tên gói. Hãy đổi thành tên riêng của bạn trước khi đăng lên Google Play,
        // vì không thể đổi sau khi đã đăng. Ví dụ: com.tenban.dongho
        applicationId = "vn.dongho.app"
        minSdk = 26
        targetSdk = 36
        // Mỗi lần build trên GitHub tăng một đơn vị, Google Play yêu cầu số này luôn tăng.
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName = "1.0"
    }

    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildFeatures {
        resValues = true
    }

    buildTypes {
        debug {
            resValue("string", "admob_app_id", testAdmobAppId)
            resValue("string", "admob_app_open_unit_id", testAppOpenUnitId)
        }
        release {
            // Đặt ADMOB_APP_ID và ADMOB_APP_OPEN_UNIT_ID (biến Variables trên GitHub) để dùng quảng cáo thật.
            resValue("string", "admob_app_id", envOr("ADMOB_APP_ID", testAdmobAppId))
            resValue("string", "admob_app_open_unit_id", envOr("ADMOB_APP_OPEN_UNIT_ID", testAppOpenUnitId))
            isMinifyEnabled = false
            if (keystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Bản 25.x yêu cầu minSdk 24 trở lên. Bộ xin ý kiến người dùng (UMP) đi kèm theo.
    implementation("com.google.android.gms:play-services-ads:25.5.0")
}

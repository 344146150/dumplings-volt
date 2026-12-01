plugins {
    id("com.android.application")
    id("kotlin-android")
    kotlin("kapt")
    id("dagger.hilt.android.plugin")
    id("com.spotify.ruler")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
    id("androidx.baselineprofile")
}

val appPackageId = "com.silviticas.dumplings"

// 签名参数全部从 local.properties 读，该文件不入库，密钥本体也放在仓库之外。
val localProps: Map<String, String> = rootProject.file("local.properties")
    .takeIf { it.exists() }
    ?.readLines()
    ?.filter { it.contains("=") && !it.trimStart().startsWith("#") }
    ?.associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
    ?: emptyMap()
val releaseStoreFilePath: String = localProps["RELEASE_STORE_FILE"].orEmpty()
val hasReleaseSigning: Boolean =
    releaseStoreFilePath.isNotBlank() && file(releaseStoreFilePath).exists()

// 调试用：local.properties 里写 UPDATE_FAKE=true，debug 包会假装检测到一个新版本，
// 方便在没有更新源的情况下验证「更新」胶囊的动画。release 包永远拿不到这个分支。
val fakeUpdate: Boolean = localProps["UPDATE_FAKE"]?.equals("true", ignoreCase = true) == true

// 更新源：优先用 local.properties 的覆盖值，没有就用仓库里的 update.json。
// 不能只依赖 local.properties——它不入库，换台机器 clone 下来包里就是空字符串，
// 更新检测会静默失效，属于"坏得没声音"的那类问题。
val updateCheckUrl: String = localProps["UPDATE_CHECK_URL"]
    ?: "https://raw.githubusercontent.com/344146150/dumplings-volt/main/update.json"

android {
    compileSdk = 35

    defaultConfig {

        applicationId = appPackageId
        minSdk = 23
        targetSdk = 35
        versionCode = 4001
        versionName = "4.0.1"

        buildConfigField("String", "UPDATE_CHECK_URL", "\"$updateCheckUrl\"")
        buildConfigField("boolean", "FAKE_UPDATE", "$fakeUpdate")

        testInstrumentationRunner = "com.silviticas.dumplings.CustomTestRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        missingDimensionStrategy("buildTypes", "release")
    }

    testOptions {
        unitTests {
            // 更新检查的单元测试会碰到 android.util.Log，让它返回默认值而不是抛 "not mocked"
            isReturnDefaultValues = true
        }
    }

    signingConfigs {        // 找不到本地密钥时退回 debug 签名，保证 clone 下来也能编译。
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFilePath)
                storePassword = localProps["RELEASE_STORE_PASSWORD"].orEmpty()
                keyAlias = localProps["RELEASE_KEY_ALIAS"].orEmpty()
                keyPassword = localProps["RELEASE_KEY_PASSWORD"].orEmpty()
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig =
                if (hasReleaseSigning) signingConfigs.getByName("release")
                else signingConfigs.getByName("debug")
        }

        debug {
            applicationIdSuffix = ".staging"
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    productFlavors {
        create("free") {
            isDefault = true
        }
        create("pro") {
            applicationIdSuffix = ".pro"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"

        freeCompilerArgs = listOf(
            "-Xopt-in=androidx.compose.material3.ExperimentalMaterial3Api",
        )
    }
    buildFeatures {
        compose = true
        viewBinding = true
        buildConfig = true
    }

    flavorDimensions("default")

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    namespace = appPackageId

    lint {
        disable += "MissingTranslation"
        abortOnError = false
    }
}

ruler {
    abi.set("arm64-v8a")
    locale.set("en")
    screenDensity.set(480)
    sdkVersion.set(27)
}

dependencies {

    api(project(":common"))
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    testImplementation("junit:junit:4.13.2")
    // JVM 单测里替换 Android 的 org.json 桩实现，否则 JSONObject 全是空方法
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation("androidx.test.ext:junit-ktx:1.2.1")
    // Test rules and transitive dependencies:
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:${Versions.compose}")
    "baselineProfile"(project(":baselineprofile"))
    // Needed for createAndroidComposeRule, but not createComposeRule:
    debugImplementation("androidx.compose.ui:ui-test-manifest:${Versions.compose}")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:${Versions.compose}")
    debugImplementation("androidx.compose.ui:ui-tooling:${Versions.compose}")

    implementation(Deps.Compose.ui)
    implementation(Deps.Compose.uiTooling)
    implementation(Deps.Compose.uiToolingPreview)
    implementation(Deps.Compose.uiViewBinding)
    // 图标只保留 core（约 49 个基础图标）；项目实际要用的 20 个"扩展"图标已内联到
    // ui/style/DumplingsIcons.kt，不再依赖 material-icons-extended（10415 个类 / 35MB aar）。
    implementation("androidx.compose.material:material-icons-core:${Versions.compose}")
    implementation(Deps.Compose.activity)
    implementation(Deps.Compose.runtimeLiveData)
    implementation(Deps.Lifecycle.viewModelCompose)
    implementation(Deps.Lifecycle.viewModelKtx)
    implementation(Deps.Lifecycle.runtimeCompose)
    implementation(Deps.Pinyin.pinyin4j)
    // 本工程不直接用 androidx.navigation（导航是 ui/redux 自己实现的），但 hilt-navigation-compose:1.2.0
    // 会传递引入 navigation-compose:2.5.1。保留这行只是把版本锚到 2.9.1，删掉会静默降级。
    implementation("androidx.navigation:navigation-compose:2.9.1")

    implementation("androidx.compose.material3:material3:1.4.0-alpha14")
    implementation("androidx.compose.material3:material3-android:1.4.0-alpha14")

    implementation("androidx.appcompat:appcompat:1.7.1")

    // XML Libraries
    implementation("org.jetbrains.kotlin:kotlin-stdlib:${Versions.kotlin}")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")

    kapt("androidx.room:room-compiler:${Versions.room}")

    // dependency injection
    implementation("com.google.dagger:hilt-android:${Versions.hilt}")
    kapt("com.google.dagger:hilt-android-compiler:${Versions.hilt}")
    implementation("androidx.hilt:hilt-work:1.2.0")
    // When using Kotlin.
    kapt("androidx.hilt:hilt-compiler:1.2.0")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // zxing library
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // For instrumented tests.
    androidTestImplementation("com.google.dagger:hilt-android-testing:2.56.2")
    // ...with Kotlin.
    kaptAndroidTest("com.google.dagger:hilt-android-compiler:${Versions.hilt}")

    // For Robolectric tests.
    testImplementation("com.google.dagger:hilt-android-testing:2.56.2")
    // ...with Kotlin.
    kaptTest("com.google.dagger:hilt-android-compiler:${Versions.hilt}")

    implementation("me.saket.cascade:cascade-compose:2.3.0")

    implementation("androidx.biometric:biometric:1.1.0")
}

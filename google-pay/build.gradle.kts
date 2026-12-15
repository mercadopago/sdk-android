import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.klint)
    id(MavenConfig.MAVEN_PUBLISH)
}

publishing {
    publications {
        register<MavenPublication>(MavenConfig.RELEASE) {
            groupId = MavenConfig.GROUP_ID
            artifactId = GooglePaySDKConfig.ARTIFACT_ID
            version = GooglePaySDKConfig.VERSION_NAME
            afterEvaluate {
                from(components[MavenConfig.RELEASE])
            }
        }
    }
    repositories {
        maven {
            name = MavenConfig.NEXUS_NAME
            credentials {
                username = System.getenv(MavenConfig.USERNAME)
                password = System.getenv(MavenConfig.PASSWORD)
            }
            url = uri(MavenConfig.NEXUS_URL)
        }
    }
}

android {
    namespace = "com.mercadopago.sdk.android.googlepay"
    compileSdk = MercadoPagoSDKConfig.COMPILE_SDK

    defaultConfig {
        minSdk = MercadoPagoSDKConfig.MIN_SDK
        version = GooglePaySDKConfig.VERSION_NAME

        val secretPropertiesFile = rootProject.file("secrets.properties")
        val secretProperties = Properties()
        runCatching {
            secretProperties.load(FileInputStream(secretPropertiesFile))
        }

        buildConfigField(
            "String",
            "PRODUCT_ID",
            secretProperties.getProperty("coreMethods.productId", "\"\""),
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = MercadoPagoSDKConfig.sourceCompatibility
        targetCompatibility = MercadoPagoSDKConfig.targetCompatibility
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    kotlinOptions {
        jvmTarget = MercadoPagoSDKConfig.JVM_TARGET
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(projects.core)
    implementation(projects.sdkAndroid)
    implementation(libs.squareup.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.device.sdk)
    implementation(libs.play.services.wallet)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.compose.pay.button)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.coroutines.test)
    testImplementation(libs.okhttp.mockWebServer)
    testImplementation(libs.koin.test)
    testImplementation(libs.kotlin.mockk)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.test)
    debugImplementation(libs.androidx.compose.test.manifest)
}

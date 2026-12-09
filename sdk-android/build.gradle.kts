import com.mercadopago.sdk.android.BomConfig
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id(MavenConfig.MAVEN_PUBLISH)
}

publishing {
    publications {
        register<MavenPublication>(MavenConfig.RELEASE) {
            groupId = MavenConfig.GROUP_ID
            artifactId = MercadoPagoSDKConfig.ARTIFACT_ID
            version = MercadoPagoSDKConfig.VERSION_NAME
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
    namespace = "com.mercadopago.sdk.android"
    compileSdk = MercadoPagoSDKConfig.COMPILE_SDK

    defaultConfig {
        minSdk = MercadoPagoSDKConfig.MIN_SDK
        version = MercadoPagoSDKConfig.VERSION_NAME
        buildConfigField("String", "SdkVersion", "\"${BomConfig.VERSION_NAME}\"")

        val secretPropertiesFile = rootProject.file("secrets.properties")
        val secretProperties = Properties()
        runCatching {
            secretProperties.load(FileInputStream(secretPropertiesFile))
        }

        buildConfigField(
            "String",
            "CORE_METHODS_PRODUCT_ID",
            secretProperties.getProperty("coreMethods.productId", "\"\""),
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = MercadoPagoSDKConfig.sourceCompatibility
        targetCompatibility = MercadoPagoSDKConfig.targetCompatibility
    }
    kotlinOptions {
        jvmTarget = MercadoPagoSDKConfig.JVM_TARGET
    }
    buildFeatures {
        buildConfig = true
    }
    apply(plugin = "org.jetbrains.dokka")
}

tasks.named(MercadoPagoSDKConfig.DOKKA_HTML, org.jetbrains.dokka.gradle.DokkaTask::class).configure {
    outputDirectory.set(layout.buildDirectory.dir(MercadoPagoSDKConfig.DOKKA_DIR))
    dokkaSourceSets {
        configureEach {
            perPackageOption {
                matchingRegex.set(MercadoPagoSDKConfig.DOKKA_IGNORE_PACKAGES)
                suppress.set(true)
            }
        }
    }
}

dependencies {
    api(projects.core)
    api(projects.analytics)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    api(libs.androidx.datastore)
    api(libs.device.sdk)
    implementation(libs.mercadopago.featureflags)

    testImplementation(libs.junit)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
    testImplementation(libs.kotlin.mockk)
    testImplementation(libs.cashapp.turbine)
    testImplementation(libs.kotlin.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

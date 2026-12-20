import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Enderecos locais ficam em local.properties (gitignored), nunca no repositorio.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun localProp(nome: String, padrao: String): String = localProps.getProperty(nome) ?: padrao

android {
    namespace = "com.taylor.pentestlink"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.taylor.pentestlink"
        minSdk = 29
        targetSdk = 36
        versionCode = 24
        versionName = "1.24"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "URL_ARCH", "\"${localProp("spook.urlArch", "http://127.0.0.1:5000")}\"")
        buildConfigField("String", "URL_HUB_UMBREL", "\"${localProp("spook.urlHubUmbrel", "http://127.0.0.1:5000")}\"")
        buildConfigField("String", "URL_HUB_ORACLE", "\"${localProp("spook.urlHubOracle", "http://127.0.0.1:5000")}\"")
        buildConfigField("String", "IP_ARCH", "\"${localProp("spook.ipArch", "127.0.0.1")}\"")
        buildConfigField("String", "IP_UMBREL", "\"${localProp("spook.ipUmbrel", "127.0.0.1")}\"")
        buildConfigField("String", "IP_ORACLE", "\"${localProp("spook.ipOracle", "127.0.0.1")}\"")
        buildConfigField("String", "IP_POCO", "\"${localProp("spook.ipPoco", "127.0.0.1")}\"")
        buildConfigField("String", "URL_REDMI_LEGACY", "\"${localProp("spook.urlRedmiLegacy", "http://127.0.0.1:8765/")}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.documentfile:documentfile:1.1.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation(libs.androidx.compose.foundation)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime.ktx)

    // Markdown rendering (Markwon)
    implementation(libs.markwon.core)
    implementation(libs.markwon.ext.table)
    implementation(libs.markwon.ext.strikethrough)
    implementation(libs.markwon.ext.tasklist)
    implementation(libs.markwon.ext.html)
    implementation(libs.markwon.image.glide)
    implementation(libs.glide)
    ksp(libs.glide.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("io.socket:socket.io-client:2.1.0") {
        exclude(group = "org.json", module = "json")
    }
}
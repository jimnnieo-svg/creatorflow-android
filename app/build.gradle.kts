plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.jimin.creatorflow"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.jimin.creatorflow"
        minSdk = 26
        targetSdk = 35
        versionCode = 4
        versionName = "0.5.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    testBuildType = "step06"
    // Optional external credentials keep Windows/local Debug builds usable without private files.
    val reviewStore = providers.environmentVariable("CREATORFLOW_REVIEW_KEYSTORE").orNull
    if (reviewStore != null) signingConfigs.create("review") {
        storeFile = file(reviewStore)
        storePassword = providers.environmentVariable("CREATORFLOW_REVIEW_STORE_PASSWORD").get()
        keyAlias = providers.environmentVariable("CREATORFLOW_REVIEW_KEY_ALIAS").get()
        keyPassword = providers.environmentVariable("CREATORFLOW_REVIEW_KEY_PASSWORD").get()
    }
    buildTypes.getByName("debug") {
        applicationIdSuffix = ".review"
        versionNameSuffix = "-review"
        resValue("string", "app_name", "CreatorFlow 검토")
        if (reviewStore != null) signingConfig = signingConfigs.getByName("review")
    }
    // A separate package lets local STEP06 QA run without replacing a cloud-signed .review install.
    buildTypes.create("step06") {
        initWith(buildTypes.getByName("debug"))
        applicationIdSuffix = ".review.step06"
        versionNameSuffix = "-step06-qa"
    }
    sourceSets.getByName("androidTest").assets.srcDir("$projectDir/schemas")
    buildFeatures { viewBinding = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    lint { abortOnError = true; warningsAsErrors = true }
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }
dependencies {
    implementation(libs.androidx.core)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.runtime)
    implementation(libs.coroutines.android)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.exif)
    implementation(libs.mlkit.latin)
    implementation(libs.mlkit.korean)
    testImplementation(libs.junit)
    androidTestImplementation(libs.room.testing)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.espresso.core)

}

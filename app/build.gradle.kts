plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
}

android {
    namespace = "com.app.barsys"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.app.barsys"
        minSdk = 24
        targetSdk = 35
        versionCode = 30
        versionName = "2.1.9"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        compose = true
        viewBinding = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    lint {
        abortOnError = false
    }
}

dependencies {
    //Password : barsysall@03
    //Alias : BarsysAll

    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("com.google.code.gson:gson:2.13.2")
    implementation(platform("androidx.compose:compose-bom:2025.11.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("com.google.firebase:firebase-messaging-ktx:24.1.2")
    implementation("com.google.android.gms:play-services-auth:21.4.0")
    implementation("com.google.firebase:firebase-dynamic-links-ktx:22.1.0")
    implementation(project(":circularprogressbar"))
    implementation("androidx.activity:activity:1.11.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.11.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation("com.github.yesterselga:country-picker-android:2.0")
    implementation("net.yslibrary.keyboardvisibilityevent:keyboardvisibilityevent:3.0.0-RC3")

    implementation("com.robertlevonyan.view:MaterialChipView:3.0.8")
    implementation("com.google.android.flexbox:flexbox:3.0.0")

    implementation("com.makeramen:roundedimageview:2.3.0")

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("com.squareup.okhttp3:logging-interceptor:5.3.1")

    //noinspection GradleDependency
    implementation("com.squareup:otto:1.3.8")
    implementation("com.github.bumptech.glide:glide:5.0.5")

    //room
    implementation("androidx.room:room-runtime:2.8.3")
    kapt("androidx.room:room-compiler:2.8.3")

    implementation("com.google.android.exoplayer:exoplayer-core:2.19.1")
    implementation("com.google.android.exoplayer:exoplayer-ui:2.19.1")

    implementation("com.github.welcome2c:LottieProgressDialog:1.0.1")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("no.nordicsemi.android:ble:2.1.1")
    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))

    implementation("androidx.activity:activity-ktx:1.11.0")

    implementation("io.github.ShawnLin013:number-picker:2.4.13")

    implementation("io.coil-kt:coil:1.2.0")
    implementation("io.coil-kt:coil-svg:1.2.0")

    //implementation("com.shunan.circularprogressview:circular-progress-view:1.1.4")

    implementation("com.google.firebase:firebase-crashlytics:20.0.3")
    implementation("com.google.firebase:firebase-analytics:23.0.0")

    implementation("com.google.android.gms:play-services-auth-api-phone:18.3.0")
    // ADM & FCM push providers
    implementation("com.urbanairship.android:urbanairship-fcm:17.8.0")
    implementation("com.urbanairship.android:urbanairship-adm:17.8.0")

    // In-App Messaging
    implementation("com.urbanairship.android:urbanairship-automation:17.8.0")

    // Message Center
    implementation("com.urbanairship.android:urbanairship-message-center:17.8.0")

    //BlurView
    implementation("com.github.Dimezis:BlurView:version-2.0.5")

    // Flutter Module
    /*debugImplementation("com.barsys.flutter_module:flutter_debug:1.0")
    releaseImplementation("com.barsys.flutter_module:flutter_release:1.0")*/

    // Kochava
    implementation("com.kochava.tracker:tracker:5.6.0")
    //sdp, ssp
    implementation("com.intuit.sdp:sdp-android:1.1.1")
    implementation("com.intuit.ssp:ssp-android:1.1.1")
    //appflyer
    implementation("com.appsflyer:af-android-sdk:6.12.3")
    //flex-box layout
    implementation("com.google.android.flexbox:flexbox:3.0.0")
}
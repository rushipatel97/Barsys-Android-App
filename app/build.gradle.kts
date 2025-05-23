plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.app.barsys"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.app.barsys"
        minSdk = 23
        targetSdk = 35
        versionCode = 17
        versionName = "2.0.9"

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

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation(platform("androidx.compose:compose-bom:2023.08.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.google.firebase:firebase-messaging-ktx:23.4.1")
    implementation("com.google.android.gms:play-services-auth:21.0.0")
    implementation("com.google.firebase:firebase-dynamic-links-ktx:21.2.0")
    implementation(project(":circularprogressbar"))
    implementation("androidx.activity:activity:1.10.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2023.08.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation("com.github.yesterselga:country-picker-android:2.0")
    implementation("net.yslibrary.keyboardvisibilityevent:keyboardvisibilityevent:3.0.0-RC2")

    implementation("com.robertlevonyan.view:MaterialChipView:3.0.8")
    implementation("com.google.android.flexbox:flexbox:3.0.0")

    implementation("com.makeramen:roundedimageview:2.3.0")

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.10.0")

    //noinspection GradleDependency
    implementation("com.squareup:otto:1.3.8")
    implementation("com.github.bumptech.glide:glide:4.13.2")

    //room
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    implementation("com.google.android.exoplayer:exoplayer-core:2.19.1")
    implementation("com.google.android.exoplayer:exoplayer-ui:2.19.1")

    implementation("com.github.welcome2c:LottieProgressDialog:1.0.1")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("no.nordicsemi.android:ble:2.1.1")
    implementation(platform("com.google.firebase:firebase-bom:32.8.1"))

    implementation("androidx.activity:activity-ktx:1.6.1")

    implementation("io.github.ShawnLin013:number-picker:2.4.13")

    implementation("io.coil-kt:coil:1.2.0")
    implementation("io.coil-kt:coil-svg:1.2.0")

    //implementation("com.shunan.circularprogressview:circular-progress-view:1.1.4")

    implementation("com.google.firebase:firebase-crashlytics:19.0.0")
    implementation("com.google.firebase:firebase-analytics:22.0.0")

    implementation("com.google.android.gms:play-services-auth-api-phone:18.1.0")

    val airshipVersion = "17.8.0"
    // ADM & FCM push providers
    implementation("com.urbanairship.android:urbanairship-fcm:$airshipVersion")
    implementation("com.urbanairship.android:urbanairship-adm:$airshipVersion")

    // In-App Messaging
    implementation("com.urbanairship.android:urbanairship-automation:$airshipVersion")

    // Message Center
    implementation("com.urbanairship.android:urbanairship-message-center:$airshipVersion")

    //BlurView
    implementation ("com.github.Dimezis:BlurView:version-2.0.5")

    // Flutter Module
    /*debugImplementation("com.barsys.flutter_module:flutter_debug:1.0")
    releaseImplementation("com.barsys.flutter_module:flutter_release:1.0")*/

    // Kochava
    implementation("com.kochava.tracker:tracker:5.6.0")
    //sdp, ssp
    implementation ("com.intuit.sdp:sdp-android:1.1.1")
    implementation ("com.intuit.ssp:ssp-android:1.1.1")
    //appflyer
    implementation ("com.appsflyer:af-android-sdk:6.12.3")
    //flex-box layout
    implementation("com.google.android.flexbox:flexbox:3.0.0")
}


plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("io.objectbox")
    id("com.google.gms.google-services")
    }

android {
    namespace = "com.bulkemailsend.gboxmail360"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bulkemailsend.gboxmail360"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("gboxmail-debug.keystore")
            storePassword = "android123"
            keyAlias = "gboxmail-key"
            keyPassword = "android123"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/LICENSE"
            excludes += "/META-INF/LICENSE.txt"
            excludes += "/META-INF/LICENSE.md"
            excludes += "/META-INF/license.txt"
            excludes += "/META-INF/NOTICE"
            excludes += "/META-INF/NOTICE.txt"
            excludes += "/META-INF/NOTICE.md"
            excludes += "/META-INF/notice.txt"
            excludes += "/META-INF/ASL2.0"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation("androidx.compose.material:material-icons-extended:1.7.5")
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.google.http.client.android)
    // Gmail API dependencies
    implementation("com.google.api-client:google-api-client-android:2.8.1") {
        exclude(group = "javax.activation", module = "activation")
        exclude(group = "javax.mail", module = "mail")
    }
    implementation("com.google.apis:google-api-services-gmail:v1-rev20220404-2.0.0") {
        exclude(group = "javax.activation", module = "activation")
        exclude(group = "javax.mail", module = "mail")
    }
    implementation("com.sun.mail:android-mail:1.6.8") {
        exclude(group = "javax.activation", module = "activation")
    }
    implementation("com.sun.mail:android-activation:1.6.8")


// यह FirebaseAuth, FirebaseUser, और GoogleAuthProvider के लिए है।
    implementation(libs.firebase.auth.ktx)

// Google साइन-इन के लिए ऑथेंटिकेशन लाइब्रेरी भी जोड़ें।
    implementation(libs.play.services.auth.v2120)


// यह FirebaseDatabase, DataSnapshot, DatabaseError, और ValueEventListener के लिए है।
    implementation(libs.firebase.database.ktx)

// Firestore dependencies for email tracking
    implementation("com.google.firebase:firebase-firestore-ktx:25.1.4")
    implementation("com.google.firebase:firebase-functions-ktx:21.2.1")
// Firestore के लिए gRPC डिपेंडेंसी जोड़ें
    implementation("io.grpc:grpc-okhttp:1.75.0")

    // Image loading library for user profile photos
    implementation("io.coil-kt:coil-compose:2.5.0")

    // Gson for JSON serialization in preferences
    implementation("com.google.code.gson:gson:2.10.1")


    implementation(libs.objectbox.kotlin)  // ✅ ObjectBox

    // Apache POI for Excel file handling
    implementation("org.apache.poi:poi:5.2.5")
    implementation("org.apache.poi:poi-ooxml:5.2.5")

    // CSV parsing
    implementation("com.opencsv:opencsv:5.9")


}
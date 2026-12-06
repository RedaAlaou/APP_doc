plugins {
    id("com.android.application")
}

android {
    namespace = "com.docmystere"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.docmystere"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        // Adresse du backoffice : modifiable dans gradle.properties (docmystere.baseUrl)
        val baseUrl = (project.findProperty("docmystere.baseUrl") as String?)
            ?: "http://localhost:8081/docmystere-backoffice/"
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")

        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] = "$projectDir/schemas"
            }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
        // dataBinding explicitement désactivé pour éviter le conflit
        dataBinding = false
    }
}

configurations.all {
    resolutionStrategy {
        // Force la résolution des conflits de versions
        force("androidx.databinding:databinding-common:8.2.0")
    }
}

dependencies {

    // ==================== ANDROID CORE ====================
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ==================== MVVM ====================
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime:2.7.0")

    // ==================== ROOM ====================
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    // ==================== RETROFIT ====================
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // ==================== TESTS ====================
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // ==================== GLIDE ====================
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    implementation("com.github.chrisbanes:PhotoView:2.3.0")

}
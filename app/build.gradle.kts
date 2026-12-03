plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.shopmini"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.shopmini"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

//   Retrofit & GSON: untuk request REST API & ubah JSON jadi object java
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

//    Glide: untuk load & cache gambar produk dari URL ke ImageView
    implementation("com.github.bumptech.glide:glide:4.16.0")
//    ViewPager2: Untuk swipeable galeri gambar di halaman Detail Product
    implementation("androidx.viewpager2:viewpager2:1.1.0")



    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
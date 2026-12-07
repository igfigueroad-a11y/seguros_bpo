plugins {
    id("jacoco")
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "cl.duocuc.miregistro"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.duocuc.miregistro"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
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
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    //Librerias para el ciclo de vida del viewmodel

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")
}

jacoco {
    toolVersion = "0.8.12"
}

val clasesDominioYValidaciones = files({
    val buildDir = layout.buildDirectory.get().asFile
    val candidatos = listOf(
        file("$buildDir/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"),
        file("$buildDir/tmp/kotlin-classes/debug")
    )
    val dirReal = candidatos.firstOrNull { it.exists() } ?: candidatos.first()
    fileTree(dirReal) {
        include(
            "**/utils/Validaciones*.class",
            "**/model/RolUsuario*.class"
        )
    }
})

val datosEjecucionJacoco = files(
    fileTree(layout.buildDirectory.dir("outputs/unit_test_code_coverage/debugUnitTest")) {
        include("**/*.exec", "**/*.ec")
    },
    fileTree(layout.buildDirectory.dir("jacoco")) {
        include("**/*.exec", "**/*.ec")
    }
)

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    classDirectories.setFrom(clasesDominioYValidaciones)
    executionData.setFrom(datosEjecucionJacoco)
}

tasks.register<JacocoCoverageVerification>("validarCobertura") {
    dependsOn("jacocoTestReport")
    classDirectories.setFrom(clasesDominioYValidaciones)
    executionData.setFrom(datosEjecucionJacoco)
    violationRules {
        rule {
            limit {
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

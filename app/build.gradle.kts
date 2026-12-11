import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
}

if (file("google-services.json").exists()) {
    pluginManager.apply("com.google.gms.google-services")
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}

val keystorePath = localProperties.getProperty("kaban.keystore.path") ?: localProperties.getProperty("KEYSTORE_PATH")
val keystorePassword = localProperties.getProperty("kaban.keystore.password") ?: localProperties.getProperty("KEYSTORE_PASSWORD")
val keyAlias = localProperties.getProperty("kaban.key.alias") ?: localProperties.getProperty("KEY_ALIAS")
val keyPassword = localProperties.getProperty("kaban.key.password") ?: localProperties.getProperty("KEY_PASSWORD")

val hasReleaseSigning = !keystorePath.isNullOrBlank() &&
    !keystorePassword.isNullOrBlank() &&
    !keyAlias.isNullOrBlank() &&
    !keyPassword.isNullOrBlank()

android {
    namespace = "com.aetherbyte.kaban"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aetherbyte.kaban"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            val path = keystorePath!!
            val storePass = keystorePassword!!
            val alias = keyAlias!!
            val pass = keyPassword!!
            create("release") {
                storeFile = file(path)
                storePassword = storePass
                keyAlias = alias
                keyPassword = pass
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    androidComponents {
        onVariants { variant ->
            variant.outputs.forEach { output ->
                output.outputFileName.set("kaban-1.0-${variant.name}.apk")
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

    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }

    sourceSets {
        getByName("androidTest") {
            assets.srcDirs("$projectDir/schemas")
        }
    }
}

androidComponents {
    onVariants { variant ->
        val appVersion = extensions.getByType<com.android.build.api.dsl.ApplicationExtension>().defaultConfig.versionName ?: "1.0"
        variant.outputs.forEach { output ->
            output.outputFileName.set("${rootProject.name.lowercase()}-$appVersion-${variant.name}.apk")
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Hilt & WorkManager
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.androidx.work.runtime.ktx)

    // Persistence & Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.paging)

    // Paging & DataStore & Serialization & Coroutines & Biometric
    implementation(libs.androidx.paging.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.biometric)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    // Cloud & Firebase (Phase 12)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.facebook.login)
    implementation(libs.kotlinx.coroutines.play.services)

    // Unit tests
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)

    // Instrumented tests
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.room.testing)
}

tasks.register("verifyRules") {
    notCompatibleWithConfigurationCache("verifyRules scans project files at execution time")
    doLast {
        val srcMainDir = project.layout.projectDirectory.dir("src/main").asFile
        val appSrcDir = project.layout.projectDirectory.dir("src").asFile
        val violations = mutableListOf<String>()

        fun scanFiles(dir: File, predicate: (File) -> Boolean, checkLine: (File, Int, String) -> String?) {
            if (!dir.exists()) return
            dir.walkTopDown().filter { it.isFile && predicate(it) }.forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    val lineNum = index + 1
                    checkLine(file, lineNum, line)?.let { violation ->
                        violations.add("VR-$violation ${file.absolutePath}:$lineNum: $line")
                    }
                }
            }
        }

        // VR-1: app/src/** -> fallbackToDestructiveMigration
        scanFiles(appSrcDir, { true }) { _, _, line ->
            if (line.contains("fallbackToDestructiveMigration")) "1" else null
        }

        // VR-2: src/main -> GlobalScope
        scanFiles(srcMainDir, { true }) { _, _, line ->
            if (line.contains("GlobalScope")) "2" else null
        }

        // VR-3: src/main -> LiveData
        scanFiles(srcMainDir, { true }) { _, _, line ->
            if (line.contains("LiveData")) "3" else null
        }

        // VR-4: src/main -> empty catch block: catch(...) { }
        val catchRegex = Regex("""catch\s*\([^)]*\)\s*\{\s*\}""")
        scanFiles(srcMainDir, { true }) { _, _, line ->
            if (catchRegex.containsMatchIn(line)) "4" else null
        }

        // VR-5: src/main/**/domain/** -> import android. or androidx. (except androidx.paging.)
        scanFiles(srcMainDir, { it.absolutePath.replace('\\', '/').contains("/domain/") }) { _, _, line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("import android.") || (trimmed.startsWith("import androidx.") && !trimmed.startsWith("import androidx.paging."))) "5" else null
        }

        // VR-6: src/main outside /data/ and /di/ -> import androidx.room
        scanFiles(srcMainDir, { file ->
            val path = file.absolutePath.replace('\\', '/')
            !path.contains("/data/") && !path.contains("/di/")
        }) { _, _, line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("import androidx.room")) "6" else null
        }

        // VR-7: src/main except Color.kt, Categories.kt, DefaultCategories.kt -> color hex literals 0x[0-9A-Fa-f]{6,8}
        val hexRegex = Regex("""0x[0-9A-Fa-f]{6,8}""")
        scanFiles(srcMainDir, { file ->
            val name = file.name
            name != "Color.kt" && name != "Categories.kt" && name != "DefaultCategories.kt"
        }) { _, _, line ->
            if (hexRegex.containsMatchIn(line)) "7" else null
        }

        // VR-8: domain and data -> Minor...: Double or Float
        val moneyFloatRegex = Regex("""Minor[A-Za-z]*\s*:\s*(Double|Float)""")
        scanFiles(srcMainDir, { file ->
            val path = file.absolutePath.replace('\\', '/')
            path.contains("/domain/") || path.contains("/data/")
        }) { _, _, line ->
            if (moneyFloatRegex.containsMatchIn(line)) "8" else null
        }

        // VR-9: domain and data -> LocalDate.now(), System.currentTimeMillis, Instant.now(), LocalDateTime.now() without clock
        scanFiles(srcMainDir, { file ->
            val path = file.absolutePath.replace('\\', '/')
            path.contains("/domain/") || path.contains("/data/")
        }) { _, _, line ->
            if (line.contains("LocalDate.now()") || line.contains("System.currentTimeMillis") || line.contains("Instant.now()") || line.contains("LocalDateTime.now()")) "9" else null
        }

        // VR-10: feature and core/designsystem (except *Previews.kt) -> hard-coded UI text Text("...", text="..."
        val hardcodedTextRegex = Regex("""(Text\(\s*"|text\s*=\s*"|contentDescription\s*=\s*"[^"]+")""")
        scanFiles(srcMainDir, { file ->
            val path = file.absolutePath.replace('\\', '/')
            val name = file.name
            (path.contains("/feature/") || path.contains("/core/designsystem/")) && !name.endsWith("Previews.kt")
        }) { _, _, line ->
            if (hardcodedTextRegex.containsMatchIn(line)) "10" else null
        }

        // VR-11: okhttp, retrofit, HttpURLConnection anywhere;
        // and outside data/cloud/, feature/account/, di/: java.net., com.google.firebase, com.google.android.gms, androidx.credentials, com.google.android.libraries.identity, com.facebook
        scanFiles(srcMainDir, { file -> file.name != "AndroidManifest.xml" }) { file, _, line ->
            val path = file.absolutePath.replace('\\', '/')
            if (line.contains("okhttp") || line.contains("retrofit") || line.contains("HttpURLConnection")) {
                "11"
            } else if (!path.contains("/data/cloud/") && !path.contains("/feature/account/") && !path.contains("/di/")) {
                if (line.contains("java.net.") ||
                    line.contains("com.google.firebase") ||
                    line.contains("com.google.android.gms") ||
                    line.contains("androidx.credentials") ||
                    line.contains("com.google.android.libraries.identity") ||
                    line.contains("com.facebook")
                ) {
                    "11"
                } else null
            } else null
        }

        // VR-12: feature -> raw breakpoints widthDp, maxWidth, screenWidthDp <, >, <=, >= numbers
        val breakpointRegex = Regex("""(screenWidthDp|(widthDp|maxWidth)\s*[<>]=?\s*[0-9])""")
        scanFiles(srcMainDir, { file ->
            file.absolutePath.replace('\\', '/').contains("/feature/")
        }) { _, _, line ->
            if (breakpointRegex.containsMatchIn(line)) "12" else null
        }

        // VR-13: AndroidManifest.xml must not declare android.permission.INTERNET; .gitignore must contain google-services.json
        val manifestFile = File(srcMainDir, "AndroidManifest.xml")
        if (manifestFile.exists()) {
            manifestFile.readLines().forEachIndexed { index, line ->
                if (line.contains("android.permission.INTERNET")) {
                    violations.add("VR-13 ${manifestFile.absolutePath}:${index + 1}: $line")
                }
            }
        }
        val gitignoreFile = project.rootProject.file(".gitignore")
        if (gitignoreFile.exists()) {
            val hasGoogleServices = gitignoreFile.readLines().any { it.trim().contains("google-services.json") }
            if (!hasGoogleServices) {
                violations.add("VR-13 ${gitignoreFile.absolutePath}:1: .gitignore must contain google-services.json")
            }
        }

        // VR-14: src/main -> @Suppress or @file:Suppress with word unused
        val suppressRegex = Regex("""@Suppress\(.*unused.*\)""")
        val fileSuppressRegex = Regex("""@file:Suppress\(.*unused.*\)""")
        scanFiles(srcMainDir, { true }) { _, _, line ->
            if (suppressRegex.containsMatchIn(line) || fileSuppressRegex.containsMatchIn(line)) "14" else null
        }

        if (violations.isNotEmpty()) {
            val msg = "\n--- RULE VIOLATIONS DETECTED ---\n" + violations.joinToString("\n")
            throw GradleException(msg)
        } else {
            println("verifyRules: All architecture rules passed successfully.")
        }
    }
}

tasks.named("check") {
    dependsOn("verifyRules")
}

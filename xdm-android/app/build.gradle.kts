import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "xdm.android"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.jakepanlilio2000.xdmenhanced"
        minSdk = 24
        targetSdk = 36
        versionCode = 10400
        versionName = "1.4.0"
    }

    // Release signing from Gradle properties or CI env vars (never committed to git):
    //   xdm.upload.storeFile / ANDROID_KEYSTORE_FILE
    //   xdm.upload.storePassword / ANDROID_KEYSTORE_PASSWORD
    //   xdm.upload.keyAlias / ANDROID_KEY_ALIAS
    //   xdm.upload.keyPassword / ANDROID_KEY_PASSWORD
    // When unset, release APKs sign with the debug keystore so GitHub Release APKs remain installable.
    val uploadStore = providers.gradleProperty("xdm.upload.storeFile").orNull
        ?: System.getenv("ANDROID_KEYSTORE_FILE")?.takeIf { it.isNotBlank() }
    val uploadKey = if (uploadStore == null) null else signingConfigs.create("upload") {
        storeFile = file(uploadStore)
        storePassword = providers.gradleProperty("xdm.upload.storePassword").orNull
            ?: System.getenv("ANDROID_KEYSTORE_PASSWORD").orEmpty()
        keyAlias = providers.gradleProperty("xdm.upload.keyAlias").orNull
            ?: System.getenv("ANDROID_KEY_ALIAS").orEmpty()
        keyPassword = providers.gradleProperty("xdm.upload.keyPassword").orNull
            ?: System.getenv("ANDROID_KEY_PASSWORD").orEmpty()
    }

    buildTypes {
        release {
            signingConfig = uploadKey ?: signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.useJUnitPlatform()
            // Forward optional screenshot gallery capture flag to forked test JVM
            System.getProperty("xdm.capture.android.gallery")?.let { v ->
                it.systemProperty("xdm.capture.android.gallery", v)
            }
        }
    }

    // The compiled filter lists are memory-mapped straight from the APK, so they must be stored
    // uncompressed (the Play download is compressed anyway).
    androidResources {
        noCompress += listOf("xab", "xsl")
    }

    packaging {
        resources {
            excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/versions/9/OSGI-INF/MANIFEST.MF")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_1_8)
    }
}


/**
 * Compiles the ad blocker's built-in filter lists (adblock/lists) and scriptlet libraries
 * (adblock/scriptlets) into assets/adblock (one .xab per list, scriptlets.xsl), so the phone never parses
 * list text. See private-docs/docs/android-adblock-compiled.md.
 */
abstract class CompileAdblockAssets : JavaExec() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val lists: DirectoryProperty

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val scriptlets: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty
}

val adblockTools: Configuration by configurations.creating {
    isCanBeConsumed = false
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

val compileAdblockAssets = tasks.register<CompileAdblockAssets>("compileAdblockAssets") {
    group = "adblock"
    description = "Compiles the built-in filter lists and scriptlet libraries into the APK's assets."
    classpath = adblockTools
    mainClass.set("xdm.adblock.tools.CompileAssets")
    lists.set(rootDir.resolve("adblock/lists"))
    scriptlets.set(rootDir.resolve("adblock/scriptlets"))
    argumentProviders.add(
        CommandLineArgumentProvider {
            listOf(lists.get().asFile.path, scriptlets.get().asFile.path, outputDir.get().asFile.path)
        },
    )
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(compileAdblockAssets, CompileAdblockAssets::outputDir)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":capture"))
    implementation(project(":manager"))
    implementation(project(":adblock"))
    implementation(libs.androidx.webkit)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.libtorrent4j)
    implementation(libs.libtorrent4j.android.arm64)
    implementation(libs.libtorrent4j.android.arm)
    implementation(libs.libtorrent4j.android.x64)
    implementation(libs.libtorrent4j.android.x86)
    adblockTools(project(":adblock-tools"))

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    constraints {
        testImplementation("org.ow2.asm:asm:9.9")
        testImplementation("org.ow2.asm:asm-commons:9.9")
        testImplementation("org.ow2.asm:asm-tree:9.9")
        testImplementation("org.ow2.asm:asm-analysis:9.9")
        testImplementation("org.ow2.asm:asm-util:9.9")
    }
    testRuntimeOnly(libs.junit.vintage.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

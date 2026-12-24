import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.compose.foundation)
    implementation(libs.ktor.client.okhttp)
}

android {
    namespace = "com.chaozheng.glim"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.chaozheng.glim"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // versionCode：每次上传必须递增（Play 拒绝复用已用过的 code）。
        // versionName：与 iOS 的 MARKETING_VERSION 统一为 "1.2"，用 code 区分 build。
        // 1.1 → 1.2（2026-12-24）：App Store 的 1.1 train 已关闭（1.1 已过审），
        // 再传 1.1 的包会被 ASC 以 "Invalid Pre-Release Train" 退回。
        //             两位而不是三位是有意的：首发之前没发过补丁，1.0.0 的第三位
        //             只是个恒为 0 的占位，还得在两端各维护一次。
        //             真发补丁时直接升成 1.0.1，商店和用户都认这个写法。
        //
        // 改这里的**唯一**依据是《Google Play 发布操作手册》§二 的 versionCode 分配表；
        // 上传后立刻在该表和 §九 发版记录表补行 —— 表与 Play 对不上就会重复用号。
        // 上传前核对手上这个文件到底是 code 几：
        //     python tools/check_aab_version.py androidApp/build/outputs/bundle/release/androidApp-release.aab
        //
        // code 9 已于 2026-11-11 之前被上传过（Play 报 "Version code 9 has already
        // been used"），故这一轮从 10 起 —— 那次上传发生在 §二 表的记录之外，
        // 正是"表与 Play 对不上"的范例。
        versionCode = 13
        versionName = "1.2"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    // Release 签名：凭据放在 keystore.properties（已 gitignore），不进版本库。
    // 文件不存在时不注册该配置，assembleRelease 会输出未签名包 —— CI 与他人克隆不受影响。
    signingConfigs {
        val propsFile = rootProject.file("keystore.properties")
        if (propsFile.exists()) {
            val props = Properties().apply { propsFile.inputStream().use { load(it) } }
            create("release") {
                storeFile = rootProject.file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        getByName("release") {
            // 开启混淆与资源压缩。规则见 proguard-rules.pro —— Room/序列化/Compose
            // 都依赖反射或按名查找，规则缺失时只会在运行时崩，因此必须在提审前
            // 而不是提审时开启，留出跑通全流程的时间。
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // signingConfig 见下方 release 签名说明（需本机 keystore.properties）
            signingConfigs.findByName("release")?.let { signingConfig = it }

            // native debug symbols（Play 崩溃/ANR 分析）：AAB 含 native 代码
            // （androidx.graphics.path 等 .so），不配置则 Play 提示上传符号文件。
            // FULL = 完整符号表；产物在 outputs/native-symbols，上传 Play 控制台。
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

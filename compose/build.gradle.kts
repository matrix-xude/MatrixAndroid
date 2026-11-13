plugins {
    id("matrix.android.common")
    id("matrix.android.module")
    id("matrix.android.compose")
    id("matrix.android.router")
    id("matrix.android.hilt")
    // 下面2个已经在 "matrix.android.compose" 中引入
//    alias(libs.plugins.ksp)
//    alias(libs.plugins.kotlin.serialization)
}

android {

    defaultConfig {
        vectorDrawables {
            useSupportLibrary = true
        }
    }
}

dependencies {
    // 通用依赖已在对应的 convention plugin 中统一引入：
    // 1. matrix.android.common: :common, junit, espresso 等
    // 2. matrix.android.compose: compose-bom, material3, bundles.compose, constraintlayout-compose 等
    // 3. matrix.android.router: therouter-router, therouter-apt (ksp)
    // 4. matrix.android.module: 组件化配置

    // 在 :common 中，底层 api 了绝大部分依赖
    implementation(libs.dagger)
    ksp(libs.dagger.compiler)
    implementation(libs.hilt.navigation.compose)
}

plugins {
    // kotlin-dsl 插件内部已经默认自动应用并配置了 java-gradle-plugin
    `kotlin-dsl`
    idea // 引入 IDEA 插件
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

group = "com.xxd.matrix.buildlogic"

gradlePlugin {
    plugins {
        create("androidCommon") {
            id = "matrix.android.common"
            implementationClass = "com.xxd.matrix.plugin.AndroidCommonPlugin"
        }
        create("androidCompose") {
            id = "matrix.android.compose"
            implementationClass = "com.xxd.matrix.plugin.AndroidComposePlugin"
        }
        create("androidModule") {
            id = "matrix.android.module"
            implementationClass = "com.xxd.matrix.plugin.AndroidModulePlugin"
        }
        create("androidARouter") {
            id = "matrix.android.arouter"
            implementationClass = "com.xxd.matrix.plugin.AndroidARouterPlugin"
        }
        create("javaLibrary") {
            id = "matrix.java.library"
            implementationClass = "com.xxd.matrix.plugin.JavaLibraryPlugin"
        }
    }
}

// 关键：将 toml 中定义的插件作为 build-logic 的依赖引入
// 这样在你的 Kotlin 插件代码里 apply 时，classpath 才有对应的版本
dependencies {
    /**
     * implementation 会将 AGP 和 Kotlin 编译器的完整运行时字节码打包到你的 convention plugin 构件中。
     *     在 Gradle 插件开发中，针对 AGP、KGP 这类由根工程通过 Classpath/Plugin 统一管理的外部大插件，
     *     在 build-logic 中推荐使用 compileOnly（或 implementation 配合外部已有的 classpath），避免潜在的类加载器冲突并缩减编译体积。
     */
    compileOnly(libs.android.gradle.api) // 包含公开 DSL 的全部源码与文档注释
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.kotlin.compose.compiler.gradle.plugin)
}

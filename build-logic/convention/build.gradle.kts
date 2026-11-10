plugins {
    /* kotlin-dsl
        1.自动引入 java-gradle-plugin：为你开启 gradlePlugin { plugins { ... } } 语法
        2.自动引入 Kotlin 编译环境与运行时：使你无需显式声明 org.jetbrains.kotlin.jvm 即可编写 .kt 源码
        3.注入 Gradle API 依赖：相当于隐式为你添加了 compileOnly(gradleApi()) 和 compileOnly(localGroovy())，让你能直接调用 Plugin<Project>、Action 等接口
    */
    `kotlin-dsl`
    idea // 引入 IDEA 插件
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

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
        create("androidRouter") {
            id = "matrix.android.router"
            implementationClass = "com.xxd.matrix.plugin.AndroidRouterPlugin"
        }
        create("javaLibrary") {
            id = "matrix.java.library"
            implementationClass = "com.xxd.matrix.plugin.JavaLibraryPlugin"
        }
        create("androidHilt") {
            id = "matrix.android.hilt"
            implementationClass = "com.xxd.matrix.plugin.AndroidHiltPlugin"
        }
    }
}

// 关键：将 toml 中定义的插件对应的 Build Logic Helpers 作为依赖引入, 才能找到对应类去配置参数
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
    compileOnly(libs.ksp.gradle.plugin)
    compileOnly(libs.hilt.gradle.plugin)
}

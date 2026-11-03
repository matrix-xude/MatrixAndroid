package com.xxd.matrix.plugin

import com.xxd.matrix.plugin.tool.getPlugin
import com.xxd.matrix.plugin.tool.getVersionString
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/**
 * 包含一个基础的 Java + Kotlin Library 的插件
 *
 * 等同如下代码，版本号来自 libs.versions.toml
 * plugins {
 *     id("java-library")
 *     alias(libs.plugins.kotlin.jvm)
 * }
 * java {
 *     sourceCompatibility = JavaVersion.VERSION_11
 *     targetCompatibility = JavaVersion.VERSION_11
 * }
 * kotlin {
 *     compilerOptions {
 *         jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
 *     }
 * }
 *
 *
 * 在现代 Gradle/Kotlin 体系中，手动分别配置 JavaPluginExtension.sourceCompatibility 和 KotlinJvmProjectExtension.compilerOptions.jvmTarget 已经属于过时的做法。
 * 官方推荐统一使用 JVM Toolchain：
 * 只要设置一次 Toolchain 版本，Kotlin 编译器、Java 编译器、Javadoc 以及执行测试的 JVM 会自动全部同步对齐到该版本。
 * 即使开发者的本地环境装的是 Java 21，设置了 Toolchain 17 后 Gradle 也会自动使用/下载 Java 17 编译，彻底避免“本地 Java 版本不一致导致编译不过”的问题。
 */
class JavaLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            // 应用基础插件
            pluginManager.apply(libs.getPlugin("java-library").pluginId)
            pluginManager.apply(libs.getPlugin("kotlin-jvm").pluginId)

            // 统一配置 Java & Kotlin 编译版本与运行工具链
            val javaVersionStr = libs.getVersionString("javaVersion")
            extensions.configure(KotlinJvmProjectExtension::class.java) {
                jvmToolchain(javaVersionStr.toInt())
            }
        }
    }
}

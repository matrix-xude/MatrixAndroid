package com.xxd.matrix.plugin

import com.xxd.matrix.plugin.tool.getLibrary
import com.xxd.matrix.plugin.tool.getPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * Hilt 依赖注入标准化插件
 */
class AndroidHiltPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            // 自动应用 KSP 和 Hilt 插件
            pluginManager.apply(libs.getPlugin("ksp").pluginId)
            pluginManager.apply(libs.getPlugin("hilt").pluginId)

            dependencies {
                add("implementation", libs.getLibrary("hilt-android"))
                add("ksp", libs.getLibrary("hilt-compiler"))
            }
        }
    }
}

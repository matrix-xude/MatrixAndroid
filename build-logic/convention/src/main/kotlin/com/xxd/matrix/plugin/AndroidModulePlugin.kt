package com.xxd.matrix.plugin

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.xxd.matrix.plugin.tool.getPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/**
 * 模块化/组件化 切换插件
 */
class AndroidModulePlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            val isModularize = findProperty("isModularize")?.toString()?.toBoolean() ?: false

            if (isModularize) {
                pluginManager.apply(libs.getPlugin("android-application").pluginId)
            } else {
                pluginManager.apply(libs.getPlugin("android-library").pluginId)
            }

            extensions.configure(CommonExtension::class.java) {
                if (isModularize && this is ApplicationExtension) {
                    defaultConfig {
                        // 当作为 application 运行时需要 application id
                        applicationId = "com.xxd.${project.name}"
                    }
                }

                sourceSets.getByName("main") {
                    if (isModularize) {
                        manifest.srcFile("src/main/module/AndroidManifest.xml")
                    } else {
                        manifest.srcFile("src/main/AndroidManifest.xml")
                    }
                }
            }
        }
    }
}

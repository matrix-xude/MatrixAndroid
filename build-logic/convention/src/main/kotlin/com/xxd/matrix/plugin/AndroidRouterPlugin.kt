package com.xxd.matrix.plugin

import com.xxd.matrix.plugin.tool.getPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * 路由配置插件 (TheRouter)
 */
class AndroidRouterPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            // 1. 尝试应用 KSP（若外部已声明则跳过，若未声明则补上）
            val kspPlugin = libs.getPlugin("ksp")
            pluginManager.apply(kspPlugin.pluginId)

            // 2. 必须在withPlugin中执行， 它是延迟执行的，但它非常安全，如果外部没有加载该插件，它只是不执行，而不会报错。
            val appPluginId = libs.getPlugin("android-application").pluginId
            val libPluginId = libs.getPlugin("android-library").pluginId

            pluginManager.withPlugin(appPluginId) {
                configureDependencies(libs)
            }
            pluginManager.withPlugin(libPluginId) {
                configureDependencies(libs)
            }
        }
    }

    private fun Project.configureDependencies(libs: VersionCatalog) {
        dependencies {
            add("implementation", libs.findLibrary("therouter-router").get())
            add("ksp", libs.findLibrary("therouter-apt").get())
        }
    }
}

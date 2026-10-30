package com.xxd.matrix.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import com.google.devtools.ksp.gradle.KspExtension

/**
 * ARouter 配置插件
 */
class AndroidARouterPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            // 1. 尝试应用 KSP（若外部已声明则跳过，若未声明则补上）
            val kspId = libs.findPlugin("ksp").get().get().pluginId
            pluginManager.apply(kspId)

            // 2. 配置 KSP 路由参数,监听插件就绪：直接复用取出来的 kspId 变量
            pluginManager.withPlugin(kspId) {
                extensions.configure(KspExtension::class.java) {
                    arg("AROUTER_MODULE_NAME", project.name)
                }
            }

            // 3. 必须在withPlugin中执行， 它是延迟执行的，但它非常安全，如果外部没有加载该插件，它只是不执行，而不会报错。
            pluginManager.withPlugin(libs.findPlugin("android-application").get().get().pluginId) {
                configureDependencies(libs)
            }
            pluginManager.withPlugin(libs.findPlugin("android-library").get().get().pluginId) {
                configureDependencies(libs)
            }
        }
    }

    private fun Project.configureDependencies(libs: VersionCatalog) {
        dependencies {
            add("implementation", libs.findLibrary("arouter-api").get())
//            add("ksp", libs.findLibrary("arouter-ksp-compiler").get())
        }
    }
}

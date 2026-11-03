package com.xxd.matrix.plugin.tool

import org.gradle.api.GradleException
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.plugin.use.PluginDependency

/**
 *    author : xxd
 *    date   : 2026/11/3
 *    desc   : 原生的 libs.findPlugin("java-library").get().get() 报错不够直接
 *              第一个 .get()（处理 Optional）：如果 TOML 中漏配了 java-library，抛出 NoSuchElementException: No value present，错误信息没有任何上下文。
 *              第二个 .get()（处理 Provider）：如果插件别名解析异常，才会抛出 Provider 异常。
 *
 *              更地道、更安全的方式是直接使用 orElseThrow 抛出明确的异常，或者编写一个专用的扩展函数来提供友好的错误提示。
 */

/**
 * 安全获取 Plugin 依赖，缺失时直接抛出明确的构建异常中断 Gradle 执行
 */
fun VersionCatalog.getPlugin(alias: String): PluginDependency {
    return findPlugin(alias)
        .orElseThrow {
            GradleException("构建中断：libs.versions.toml 的 [plugins] 块中未找到 alias: '$alias'")
        }
        .get()
}

/**
 * 同样可用于安全获取 Library
 */
fun VersionCatalog.getLibrary(alias: String) =
    findLibrary(alias).orElseThrow {
        GradleException("构建中断：libs.versions.toml 的 [libraries] 块中未找到 alias: '$alias'")
    }.get()

/**
 * 同样可用于安全获取 Version
 */
fun VersionCatalog.getVersionString(alias: String): String =
    findVersion(alias).orElseThrow {
        GradleException("构建中断：libs.versions.toml 的 [versions] 块中未找到 alias: '$alias'")
    }.requiredVersion
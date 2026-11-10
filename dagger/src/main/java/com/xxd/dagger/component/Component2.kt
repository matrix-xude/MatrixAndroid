package com.xxd.dagger.component

import dagger.BindsInstance
import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : Component 自定义构建接口：@Component.Builder 与 @Component.Factory
 *
 *    【说明】：
 *    默认情况下，Dagger 会自动为 Component 生成无参的 `.create()` 静态构建方法（要求无参构造或所有 Module 可由 Dagger 默认实例化）。
 *    当需要在构建 Component 时动态传入参数（如 `@BindsInstance` 绑定外部实例）或传入特定的 `@Module` 实例时，
 *    可以通过定义内部接口来自定义构建过程：
 *
 *    1. @Component.Builder（链式 Builder 模式）：
 *       - 内部接口标注 `@Component.Builder`。
 *       - 包含 Setter 方法（返回 Builder 本身）和最终的 `fun build(): Component` 方法。
 *       - 缺点：可能漏掉某个 setter 方法导致运行时或编译报错。
 *
 *    2. @Component.Factory（单方法 Factory 模式，Dagger 2.22+ 推荐）：
 *       - 内部接口标注 `@Component.Factory`。
 *       - 只包含**唯一一个** `create(...)` 方法，将所有所需参数放在方法形参列表中。
 *       - 优点：强制在编译期校验所有必需参数，代码更简洁，防止漏传。
 */

class UserConfig @Inject constructor(val appName: String, val version: Int) {
    fun printConfig() = println("Config -> AppName: $appName, Version: $version")
}

@Module
class VersionModule {
    @Provides
    fun provideVersion(): Int = 100
}

// ---------------- 方式 1：@Component.Factory (推荐) ----------------
@Component(modules = [VersionModule::class])
interface FactoryComponent {

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance appName: String, versionModule: VersionModule): FactoryComponent
    }

    fun getUserConfig(): UserConfig
}

// ---------------- 方式 2：@Component.Builder ----------------
@Component(modules = [VersionModule::class])
interface BuilderComponent {

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun appName(appName: String): Builder
        fun versionModule(versionModule: VersionModule): Builder
        fun build(): BuilderComponent
    }

    fun getUserConfig(): UserConfig
}

fun main() {
    // 1. 使用 Factory 方式构建 Component
    val factoryComp = DaggerFactoryComponent.factory()
        .create("MatrixApp-Factory", VersionModule())
    factoryComp.getUserConfig().printConfig()

    // 2. 使用 Builder 方式构建 Component
    val builderComp = DaggerBuilderComponent.builder()
        .appName("MatrixApp-Builder")
        .versionModule(VersionModule())
        .build()
    builderComp.getUserConfig().printConfig()
}

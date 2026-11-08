package com.xxd.dagger.component

import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : 组件依赖机制（Component Dependencies）
 *
 *    【说明】：
 *    Component Dependencies 允许一个 Component 显式依赖另一个 Component 管理的依赖对象，实现组件解耦与跨层级复用。
 *
 *    【核心规则与特点】：
 *    1. 显式暴露原则：
 *       被依赖的父组件（如 CoreComponent）必须在接口中**显式声明无参提取方法（Provision Method）**，
 *       否则子组件（UserFeatureComponent）无法从父组件获取该依赖对象。
 *    2. 独立生命周期：
 *       父组件与子组件是两个互相独立的 Component 实例，生命周期互不干涉。
 *    3. 显式传入实例：
 *       创建子组件时，必须通过 Builder/Factory 显式传入已初始化的父组件实例。
 */

// 核心库提供的依赖
class GlobalToken(val token: String)

// 业务模块中的类，构造函数依赖父组件中的 GlobalToken
class UserFeature @Inject constructor(val globalToken: GlobalToken) {
    fun execute() = println("[UserFeature] 业务组件成功使用父组件 Token: ${globalToken.token}")
}

@Module
class CoreModule {
    @Provides
    fun provideGlobalToken(): GlobalToken = GlobalToken("secret-token-xyz-123")
}

// ---------------- 1. 核心/父组件 ----------------
@Component(modules = [CoreModule::class])
interface CoreComponent {
    // 【关键】：必须显式声明向上暴露的 Provision 方法！
    // 如果去掉下面这一行，UserFeatureComponent 就会因为找不到 GlobalToken 而在编译期报错
    fun getGlobalToken(): GlobalToken
}

// ---------------- 2. 业务/子组件 ----------------
// 通过 dependencies 声明依赖 CoreComponent
@Component(dependencies = [CoreComponent::class])
interface UserFeatureComponent {
    fun getUserFeature(): UserFeature
}

fun main() {
    // 1. 初始化父组件
    val coreComp = DaggerCoreComponent.create()

    // 2. 创建依赖父组件的子组件（构建时传入父组件实例）
    val userComp = DaggerUserFeatureComponent.builder()
        .coreComponent(coreComp)
        .build()

    userComp.getUserFeature().execute()
}

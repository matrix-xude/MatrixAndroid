package com.xxd.dagger.component

import dagger.Component
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : Component 的两种核心注入模式：Provision Method 与 Member Injection Method
 *
 *    【说明】：
 *    Component 是 Dagger 中连接供给方（Provider）与需求方（Consumer）的桥梁（Injector）。
 *    它向上暴露依赖的方式分为以下两种：
 *
 *    1. Provision Method（供给/提取方法）：
 *       - 无参，有返回值（如 `fun getUserInfo(): UserInfo`）。
 *       - 适用场景：调用方能拿到 Component 实例，并且主动向 Component 索取依赖对象。
 *
 *    2. Member Injection Method（成员注入方法）：
 *       - 有参（传入目标对象实例），返回 `Unit` 或该目标对象（如 `fun inject(activity: MainActivity)`）。
 *       - 适用场景：目标对象（如 Android 的 Activity/Fragment/Service）由系统框架进行实例化，
 *         无法通过 Dagger 的 @Inject constructor(...) 来创建。只能先生成目标对象，再传入 Component 
 *         的方法中完成成员变量注入（Field/Member Injection）。
 */

// 被注入的依赖对象
class UserInfo @Inject constructor() {
    fun getInfo() = "User: Alice"
}

// 模拟外部框架实例化的类（如 Android 中的 Activity）
class MainActivity {
    // 标注 @Inject 接收成员注入
    @Inject
    lateinit var userInfo: UserInfo

    fun display() {
        println("[Member Injection] MainActivity 拿到数据: ${userInfo.getInfo()}")
    }
}

@Component
interface AppBasicComponent {
    // 方式 1：Provision Method（供给方法）—— 外部显式向 Component 索取依赖
    fun getUserInfo(): UserInfo

    // 方式 2：Member Injection Method（成员注入方法）—— Component 将依赖注入到目标对象的被 @Inject 字段中
    fun inject(activity: MainActivity)
}

fun main() {
    val component = DaggerAppBasicComponent.create()

    // 1. Provision Method 测试
    val userInfo = component.getUserInfo()
    println("[Provision] 获取对象: ${userInfo.getInfo()}")

    // 2. Member Injection Method 测试
    val activity = MainActivity()
    component.inject(activity)
    activity.display()
}

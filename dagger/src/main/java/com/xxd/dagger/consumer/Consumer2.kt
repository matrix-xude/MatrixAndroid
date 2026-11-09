package com.xxd.dagger.consumer

import dagger.Component
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/8
 *    desc   : 需求方（Consumer）模式 2：字段注入（Field Injection）与 方法注入（Method Injection）
 *
 *    【说明】：
 *    当目标类（如 Android 中的 Activity / Fragment / Service / View 等）由外部系统框架负责实例化，
 *    无法在其构造函数上标注 `@Inject constructor` 时，必须使用字段注入或方法注入。
 *
 *    【1. 字段注入（Field Injection）】：
 *    - 在属性上标注 `@Inject`，属性必须声明为 `lateinit var` 且**不能为 private**（因为 Dagger 生成的注入代码需访问该变量）。
 *    - 必须配合 Component 的注入方法（如 `fun inject(activity: ProfileActivity)`）手动触发赋值。
 *
 *    【2. 方法注入（Method Injection）】：
 *    - 在类的方法上标注 `@Inject`，方法参数为所需依赖。
 *    - 执行时机：当 Component 完成该对象的构造/字段注入后，会自动调用所有被 `@Inject` 标记的方法。
 *    - 适用场景：需要在依赖注入完成后执行二次初始化操作，或者需要将依赖对象传入特定的 setter/setup 方法。
 */

// 依赖项 1：用户信息
class UserProfile @Inject constructor() {
    fun getProfileName() = "Trump"
}

// 依赖项 2：日志打印器
class AnalyticsLogger @Inject constructor() {
    fun logEvent(event: String) = println("[Analytics] 记录事件: $event")
}

// 模拟外部系统创的 Activity（只能做成员注入）
class ProfileActivity {

    // 1. 字段注入（Field Injection）：不能为 private！
    @Inject
    lateinit var userProfile: UserProfile

    private lateinit var logger: AnalyticsLogger

    // 2. 方法注入（Method Injection）：构造/字段注入完成后自动触发该方法
    @Inject
    fun setupLogger(logger: AnalyticsLogger) {
        this.logger = logger
        println("[Method Injection] setupLogger 方法被 Dagger 自动调用，传入 Logger")
    }

    fun onCreate() {
        println("[ProfileActivity] 页面启动，用户: ${userProfile.getProfileName()}")
        logger.logEvent("PROFILE_SCREEN_OPENED")
    }
}

@Component
interface ProfileComponent {
    fun inject(activity: ProfileActivity)
}

fun main() {
    // 模拟 Android 框架创建 Activity
    val activity = ProfileActivity()

    // 手动调用 Component 注入依赖
    val component = DaggerProfileComponent.create()
    component.inject(activity)

    // 页面交互测试
    activity.onCreate()
}

package com.xxd.dagger.provider

import dagger.BindsInstance
import dagger.Component
import jakarta.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : 运行时动态入参（@BindsInstance）
 *              如果构造类所需要的参数并不是静态生成的，而是运行时传入的（例如 Android 中的 Context 或来自 Intent 的 userId），通常通过 Component 的 Factory 或 Builder 提供
 *              此时，所有下游带有 @Inject constructor(context: Context) 或 @Provides fun provideX(context: Context) 的地方，都能直接使用这个 Context。
 */

// 模拟Android运行环境上下文
interface Context{
    fun contextDesc () : String
}

class NameRepo @Inject constructor(val context: Context) {
    fun getName() = "hell, ${context.contextDesc()}"
}

@Component
interface AppBox {

    @Component.Factory
    interface Factory {
        // 将 context 直接绑定进依赖图谱，它的作用范围覆盖该 Component 及其所有的子组件（Subcomponents）
        fun create(@BindsInstance context: Context): AppBox
    }

    fun getNameRepo() : NameRepo
}

fun main() {
    // 创建时，必须传入 Context，防止使用时才报错
    val appBox = DaggerAppBox.factory().create(object : Context {
        override fun contextDesc(): String {
            return "xxx"
        }
    })
    println(appBox.getNameRepo().getName())
}
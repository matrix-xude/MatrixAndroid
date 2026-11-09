package com.xxd.dagger.consumer

import dagger.Component
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Provider

/**
 *    author : xxd
 *    date   : 2026/11/8
 *    desc   : 需求方（Consumer）模式 3：按需/延迟注入（Lazy<T> 与 Provider<T>）
 *
 *    【说明】：
 *    除了直接注入依赖类型 `T` 以外，需求方还可以选择注入 `dagger.Lazy<T>` 或 `javax.inject.Provider<T>`。
 *
 *    【1. Lazy<T>（延迟加载/惰性求值）】：
 *    - 只有在第一次调用 `lazy.get()` 时，Dagger 才会真正去实例化 `T`。
 *    - 之后多次调用 `lazy.get()` 返回的都是**同一个**缓存实例（在当前注入点内）。
 *    - 适用场景：创建非常耗时/重量级的对象（如复杂引擎、数据库组件），或者只有满足特定分支条件时才使用的对象。
 *
 *    【2. Provider<T>（按需/多次获取）】：
 *    - 每次调用 `provider.get()` 时，Dagger 都会向依赖图谱重新请求一次 `T`。
 *      - 若 `T` 是无作用域（Unscoped）的，每次 `get()` 都会创建全新的对象实例。
 *      - 若 `T` 是有作用域（Scoped）的，每次 `get()` 返回该 Component 内的单例。
 *    - 适用场景：
 *      a) 需要多次生成同类型新对象的场景（如每次处理新请求都需要全新的 Handler/Task）。
 *      b) 解决两个类之间的循环依赖问题（A 依赖 Provider<B>，B 依赖 A）。
 */

// 模拟初始化开销极大的重量级对象
class HeavyEngine @Inject constructor() {
    init {
        println("[HeavyEngine] 初始化中... 耗时操作...")
    }
    fun compute() = "Engine computed result"
}

// 模拟无作用域的临时任务对象
class WorkerTask @Inject constructor() {
    val taskId: String = "TASK_${(1000..9999).random()}"
}

// 需求方类
class DashboardService @Inject constructor(
    // 延迟注入 HeavyEngine
    private val lazyEngine: Lazy<HeavyEngine>,
    // 动态 Provider 注入 WorkerTask
    private val taskProvider: Provider<WorkerTask>,
) {
    fun runComputation(needEngine: Boolean) {
        println("\n--- 1. 测试 Lazy<T> ---")
        if (needEngine) {
            println("第一次调用 lazyEngine.get()...")
            val engine1 = lazyEngine.get()
            println("第二次调用 lazyEngine.get()...")
            val engine2 = lazyEngine.get()
            println("引擎计算: ${engine1.compute()}")
            println("两次获取的是否为同一个 Lazy 实例: ${engine1 === engine2}") // true
        } else {
            println("未启用计算，HeavyEngine 不会被实例化")
        }

        println("\n--- 2. 测试 Provider<T> ---")
        val task1 = taskProvider.get()
        val task2 = taskProvider.get()
        println("Task1 ID: ${task1.taskId}")
        println("Task2 ID: ${task2.taskId}")
        println("两次 Provider.get() 是否为新对象: ${task1 !== task2}") // true
    }
}

@Component
interface DashboardComponent {
    fun getDashboardService(): DashboardService
}

fun main() {
    val comp = DaggerDashboardComponent.create()
    val dashboard = comp.getDashboardService()

    // 运行测试
    dashboard.runComputation(needEngine = true)
}

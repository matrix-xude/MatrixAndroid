package com.xxd.dagger.component

import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject
import javax.inject.Scope

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : Component 的作用域与生命周期绑定（@Scope 与 @Singleton）
 *
 *    【说明】：
 *    Dagger 中的 Scope（作用域）并不是控制内存回收的机制，而是**绑定在 Component 实例的生命周期上**。
 *
 *    【核心原理与规则】：
 *    1. 单例范围取决于 Component 实例：
 *       只要同一个 Component 实例存在，被相同 Scope 标注的对象在该 Component 内部只会被创建一次（保持单例/复用）。
 *       换了新的 Component 实例，作用域对象就会被重新创建。
 *    2. Scope 匹配约束：
 *       如果某个类（或 @Provides 方法）标注了 `@MyScope`，那么包含它的 `Component` 接口也**必须**标注相同的 `@MyScope`，否则编译报错。
 *    3. 无 Scope 标记：
 *       没有标注 Scope 的类或 @Provides 方法，每次向 Component 获取/注入时都会生成全新的对象实例。
 */

// 自定义作用域注解
@Scope
@Retention(AnnotationRetention.RUNTIME)
annotation class ActivityScope

// 1. 无 Scope 标注的依赖对象：每次提取都会重新创建
class UnscopedService @Inject constructor()

// 2. 标注了 @ActivityScope 作用域的依赖对象：在同一个 Component 实例内部是单例
@ActivityScope
class ScopedCache @Inject constructor()

@Module
class ScopeModule {
    @Provides
    @ActivityScope
    fun provideScopedCache(): ScopedCache = ScopedCache()
}

// Component 上也必须添加相同的 @ActivityScope 注解！
@ActivityScope
@Component(modules = [ScopeModule::class])
interface ScopedComponent {
    fun getUnscopedService(): UnscopedService
    fun getScopedCache(): ScopedCache
}

fun main() {
    val comp1 = DaggerScopedComponent.create()

    // 无 Scope 对象测试：同一个 Component 实例下获取两次，是不同的实例
    val u1 = comp1.getUnscopedService()
    val u2 = comp1.getUnscopedService()
    println("无 Scope 对象两次获取是否相同: ${u1 === u2}") // false

    // 有 Scope 对象测试：同一个 Component 实例下获取两次，是同一个实例
    val s1 = comp1.getScopedCache()
    val s2 = comp1.getScopedCache()
    println("同 Component 实例下 Scoped 对象两次获取是否相同: ${s1 === s2}") // true

    // 不同 Component 实例测试：Scope 对象在不同 Component 实例间不共享
    val comp2 = DaggerScopedComponent.create()
    val s3 = comp2.getScopedCache()
    println("不同 Component 实例间 Scoped 对象是否相同: ${s1 === s3}") // false
}

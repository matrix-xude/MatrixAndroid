package com.xxd.dagger.basic


import dagger.Component
import javax.inject.Inject
import javax.inject.Singleton

/**
 *    author : xxd
 *    date   : 2026/11/3
 *    desc   : dragger2 最基础入门使用
 *              @Singleton ： 并非全局单例，而是给 @@Component 提供了一个作用域，查看 ksp 编译后的文件，可以看到单例加载在
 *              CacheBoxImpl 中的 DoubleCheck上， 源码中的 ： DoubleCheck.provider(AppCache_Factory.create())
 *
 *              反例：
 *              1. 去掉 AppCache 的 @Singleton， getCache()变为 return new AppCache();
 *              2. 去掉 CacheBox 的  @Singleton, 直接报错 e: [ksp] [Dagger/IncompatiblyScopedBindings]
 *                      com.xxd.dagger.basic.CacheBox (unscoped) may not reference scoped bindings:
 *                      @Singleton class com.xxd.dagger.basic.AppCache com.xxd.dagger.basic.
 *                 这就是 AppCache 上的 @Singleton 的核心价值：
 *                      a. 指令作用：明确告诉使用了它的 Component —— “我需要被单例缓存，请在装配我的 Factory 时，在外面套一层 DoubleCheck”。
 *                      b. 编译期作用域契约校验（Scope Mismatch Check）：Dagger 在构建 DAG 图时会严格比对：无 Scope 的 Component 严禁引入有 Scope 的对象；声明了 Scope A 的 Component 严禁引入声明了 Scope B 的对象。

 */


@Singleton
class AppCache @Inject constructor() {
    val timestamp = System.currentTimeMillis()
}

// 不加 @Singleton 直接报错，作用域必须相同才是调用(这就是所谓的“生命周期”)
@Singleton
@Component
interface CacheBox {
    fun getCache(): AppCache
}

fun main() {
    val box1 = DaggerCacheBox.create()
    println(box1.getCache() === box1.getCache()) // 打印 true，同一个 Component 内是单例

    val box2 = DaggerCacheBox.create()
    println(box1.getCache() === box2.getCache()) // 打印 false！Component 销毁/重建，单例失效
}
package com.xxd.dagger.provider

import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject
import javax.inject.Named

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : @Named（内置限定符）的使用示例与原理说明
 *
 *    【说明】：
 *    @Named 是 javax.inject 包提供的官方内置 @Qualifier 限定符，其内部本质就是带有 String value 的 @Qualifier：
 *        @Qualifier
 *        public @interface Named { String value() default ""; }
 *
 *    【作用与对比】：
 *    1. 作用：当依赖图谱中存在多个同类型（如多个 String、多个 OkHttpClient 等）的 Provider 时，
 *       可以通过 @Named("key") 传入不同的字符串标识，免去为每种情况单独声明自定义注解类的繁琐。
 *    2. 对比自定义 @Qualifier：
 *       - 优点：简单快捷，不需要手写新的注解类。
 *       - 缺点：基于硬编码字符串，缺乏编译期类型安全保障，容易因拼写错误（如大小写不一致）引发依赖缺失报错。
 */

// 1. 在需要注入依赖的地方，使用 @param:Named("Key") 区分同类型（String）依赖
class NamedApiClient @Inject constructor(
    @param:Named("DevUrl") val devUrl: String,
    @param:Named("ProdUrl") val prodUrl: String
) {
    fun printUrls() {
        println("[Named示例] Dev URL  : $devUrl")
        println("[Named示例] Prod URL : $prodUrl")
    }
}


// 2. 在 @Module 的 @Provides 方法上标注对应的 @Named("Key")
@Module
class NamedUrlModule {

    @Provides
    @Named("DevUrl")
    fun provideDevUrl(): String = "https://dev.api.com"

    @Provides
    @Named("ProdUrl")
    fun provideProdUrl(): String = "https://prod.api.com"
}


// 3. Component 关联 Module
@Component(modules = [NamedUrlModule::class])
interface NamedApiComponent {
    fun getNamedApiClient(): NamedApiClient
}


fun main() {
    val apiClient = DaggerNamedApiComponent.create().getNamedApiClient()
    apiClient.printUrls()
}

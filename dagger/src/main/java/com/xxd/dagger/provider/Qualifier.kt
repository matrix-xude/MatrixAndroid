package com.xxd.dagger.provider

import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject
import javax.inject.Qualifier

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : @Qualifier（限定符）的用法示例与作用说明
 *
 *    【作用说明】：
 *      当 Dagger 依赖图谱中存在多个相同类型（如多个 String、多个 OkHttpClient 等）的 Provider 时，Dagger 无法仅凭数据类型区分到底应该注入哪一个，在编译期会抛出依赖冲突/歧义错误。
 *      @Qualifier 用于定义“限定符注解”，分别标记在 @Provides（提供方）和 @Inject / 入参（使用方）上，用来精准匹配同类型但不同用途/配置的依赖实例。
 */

// 1. 使用 @Qualifier 定义自定义限定符注解
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DevUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProdUrl


// 2. 在需要注入依赖的地方，用限定符修饰形参以区分同类型（String）依赖
class ApiClient @Inject constructor(
    @param:DevUrl val devUrl: String,
    @param:ProdUrl val prodUrl: String
) {
    fun printUrls() {
        println("Dev URL  : $devUrl")
        println("Prod URL : $prodUrl")
    }
}


// 3. 在 @Module 的 @Provides 方法上使用限定符标记各自提供的同类型依赖
@Module
class UrlModule {
    @Provides
    @DevUrl
    fun provideDevUrl(): String = "https://dev.api.com"

    @Provides
    @ProdUrl
    fun provideProdUrl(): String = "https://prod.api.com"
}


// 4. Component 关联 Module
@Component(modules = [UrlModule::class])
interface ApiComponent {
    fun getApiClient(): ApiClient
}


fun main() {
    val apiClient = DaggerApiComponent.create().getApiClient()
    apiClient.printUrls()
}

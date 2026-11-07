package com.xxd.dagger.provider

import dagger.Component
import dagger.Module
import dagger.Provides
import java.util.concurrent.TimeUnit

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : @Module 的职责与细节 : 当 @Inject 构造函数无法满足需求时，@Module 充当了“代工厂”的角色。
 *                      什么时候必须用 @Module？
 *                      1. 三方库对象：如 Retrofit、OkHttpClient、Gson。
 *                      2. 接口与实现类解耦：业务层依赖 UserRepository 接口，但具体注入的是 UserRepositoryImpl。
 *                      3. 构造过程需要复杂逻辑：比如需要读取本地配置、链式 Builder 设置超时时间等。
 *
 *             @Provides 修饰普通方法，方法体内书写完整的构建逻辑。它的方法入参同样可以被 Dagger 自动解析并注入
 */

// 模仿OkHttp
class OkHttpClient {
    var timeOutMillis: Long = 10_000L

    class Builder {

        var timeOutMillis: Long = 10_000L
        fun connectTimeout(timeout: Long, timeUnit: TimeUnit): Builder {
            return this.apply {
                timeOutMillis = timeUnit.toMillis(timeout)
            }
        }

        fun build(): OkHttpClient {
            return OkHttpClient().apply {
                timeOutMillis = this@Builder.timeOutMillis
            }
        }
    }
}

@Module
class NetworkModule {

    // 提供基础参数
    @Provides
    fun provideTimeout(): Long = 30L

    // 方法入参中的 timeout 会自动从上面的 provideTimeout 获取
    @Provides
    fun provideOkHttpClient(timeout: Long): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .build()
    }
}

@Component(modules = [NetworkModule::class])
interface NetworkBox{
    fun getOkHttpClient(): OkHttpClient
}

fun main() {
    val okHttpClient = DaggerNetworkBox.create().getOkHttpClient()
    println("OkHttpClient : timeOutMillis = ${okHttpClient.timeOutMillis}")
}
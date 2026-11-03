package com.xxd.dagger.basic

import dagger.Component
import dagger.Module
import dagger.Provides

/**
 *    author : xxd
 *    date   : 2026/11/3
 *    desc   : dragger2 最基础入门使用
 *              1. @Module : 标记提供依赖的类
 *              2. @Provides ： 标记提供依赖的方法
 */


// 模拟一个第三方库类，无法在其构造函数标注 @Inject
class DatabaseClient(val url: String) {
    fun connect() = "Connected to $url"
}

// 模块：提供对象的工厂方法
@Module
class DatabaseModule constructor(){
    @Provides
    fun provideDatabase(): DatabaseClient {
        return DatabaseClient("jdbc:mysql://localhost:3306/test")
    }
}

// 组件：关联 Module
@Component(modules = [DatabaseModule::class])
interface DatabaseBox {
    fun getDatabase(): DatabaseClient
}

fun main() {
    val database = DaggerDatabaseBox.create().getDatabase()
    println(database.connect())
}
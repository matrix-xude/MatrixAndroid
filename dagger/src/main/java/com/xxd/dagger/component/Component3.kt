package com.xxd.dagger.component

import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : Component 的模块组合（modules）与 Module 的模块包含（includes）
 *
 *    【说明】：
 *    大型项目中，依赖提供方（Module）往往按照业务或架构层级拆分（如数据库模块、网络模块、用户模块等）。
 *
 *    1. Component 的 `modules` 属性：
 *       - `@Component(modules = [ModuleA::class, ModuleB::class])`
 *       - 用于将多个独立的 Module 在 Component 中进行组合组装，形成完整的依赖图谱。
 *
 *    2. Module 的 `includes` 属性：
 *       - `@Module(includes = [BaseModule::class])`
 *       - 用于在 Module 之间建立包含/扩展关系。一个 Module 包含另一个 Module 后，
 *         Component 只需要配置根 Module 即可自动包含被引入的 Module。
 */

class DatabaseHelper(val dbName: String)
class NetworkHelper(val baseUrl: String)

class AppManager @Inject constructor(
    val dbHelper: DatabaseHelper,
    val netHelper: NetworkHelper
) {
    fun status() = println("[AppManager] DB: ${dbHelper.dbName}, Net: ${netHelper.baseUrl}")
}

// 底层模块：提供数据库相关依赖
@Module
class DatabaseConfigModule {
    @Provides
    fun provideDatabaseHelper(): DatabaseHelper = DatabaseHelper("matrix_app.db")
}

// 业务模块：使用 includes 引入基础数据库模块
@Module(includes = [DatabaseConfigModule::class])
class NetworkConfigModule {
    @Provides
    fun provideNetworkHelper(): NetworkHelper = NetworkHelper("https://api.matrix.com")
}

// Component 只需组合业务顶层模块 NetworkConfigModule，自动包含被其 includes 的 DatabaseConfigModule
@Component(modules = [NetworkConfigModule::class])
interface MultiModuleComponent {
    fun getAppManager(): AppManager
}

fun main() {
    val comp = DaggerMultiModuleComponent.create()
    comp.getAppManager().status()
}

package com.xxd.dagger.provider

import dagger.Component
import dagger.Module
import dagger.Provides
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : 研究当 dagger 中  @Inject 修饰构造函数，作为 [ 提供依赖的地方 ] ，怎么去获取构造函数需要的参数
 *              核心逻辑是“递归推导与拓扑排序”。Dagger 只要看到一个类用 @Inject constructor(...) 声明，就会检查其构造函数里的每一个形参：
 *                  1. 只要每个参数自身在依赖图谱里都能找到提供源（无论源头是另一个 @Inject 构造函数、@Provides 还是 @BindsInstance），Dagger 就会在编译期生成递归初始化的代码。
 *                  2. 如果其中任意一个参数找不到提供方，编译期就会立刻拦截报错。
 */

// 一个有Int依赖的类
class SolarSystem @Inject constructor(val plantNum: Int){
    fun desc() = println("我是一个有 $plantNum 个行星的太阳系")
}


// 模块：提供对象的工厂方法,这里就是为了提供 Int
@Module
class SystemModule{

    @Provides
    fun providePlantNumber() = 5

    // 这样会产生2个 Provider<Int>, 一旦执行过程需要 Provider<Int>，就会报错; 如果没调用到，不会报错
//    @Provides
//    fun providePlantNumber2() = 10
}

// 组件入口，必须依赖 SystemModule ，否则找不到 Provider<Int>，报错
@Component(modules = [SystemModule::class])
interface SolarSystemBox {
    fun getSolarSystem(): SolarSystem
}

fun main() {
    // 通过组件，自动产生 Provider<Int>
    val solarSystem = DaggerSolarSystemBox.builder().build().getSolarSystem()
    solarSystem.desc()

    // 手动提供 Provider<Int>
    SolarSystem_Factory.create {
        66
    }.get().desc()
}
package com.xxd.dagger.component

import dagger.Component
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import javax.inject.Inject
import javax.inject.Scope

/**
 *    author : xxd
 *    date   : 2026/11/8
 *    desc   : 探究 Scope 作用域的范围，在组合、父子 Component 之间是否共享
 *              1. 对于组合 dependencies ，组合之间作用域Scope无关系，被依赖的父Component需要显示提供 Carbon,
 *                  此 Carbon 的作用域由其父Component决定，是每次创建还是提供一个单例（当前代码有ScopeA作用域，所以提供的是单例）。
 *              2. 对于父子Component，SubComponent 作用域Scope天然继承父Scope, SubComponent 可以把父Scope的依赖当作 参数、返回值 使用
 *
 *              Dagger 2 在编译期通过组件作用域分层校验算法（Component Scoping Rules Validation）对组件树进行严格的拓扑检查。如果规则被打破，编译期会直接中断并抛出编译错误。
 */

@Scope
@Retention(AnnotationRetention.SOURCE)
annotation class ScopeA

@Scope
@Retention(AnnotationRetention.SOURCE)
annotation class ScopeB

// 共用组件，碳元素（包含原子数）
@ScopeA// 这里的@Scope标记无作用，真正起作用的标记在[提供依赖的地方]，就是CarbonModule 的 @Provides上。这里换成ScopeB 结果一样
class Carbon @Inject constructor(val atomCount: Int)

// 子组件，碳元素（包含中子数）
@ScopeB
class CarbonWithNeutron @Inject constructor(val carbon: Carbon, val neutronCount: Int)

// 碳元素 Module
@Module
class CarbonModule {
    @ScopeA
    @Provides
    fun getCarbon(): Carbon = Carbon(6)
}

// C12 元素 Module
@Module
class Carbon12Module {
    @Provides
    fun getNeutronCount(): Int = 6

    @ScopeB
    @Provides
    fun getCarbonWithNeutron(carbon: Carbon, neutronCount: Int): CarbonWithNeutron = CarbonWithNeutron(carbon, neutronCount)
}

// C14 元素 Module
@Module
class Carbon14Module {
    @Provides
    fun getNeutronCount(): Int = 8

    @ScopeB
    @Provides
    fun getCarbonWithNeutron(carbon: Carbon, neutronCount: Int): CarbonWithNeutron = CarbonWithNeutron(carbon, neutronCount)
}

@ScopeA
@Component(modules = [CarbonModule::class])
interface CarbonComponent{
    fun getCarbon(): Carbon

    fun getCarbonSubComponent(): CarbonSubComponent
}

@ScopeB // 这里不需要ScopeA，也能拿到 Carbon，证明依赖的2个Component作用域是独立的
@Component(dependencies = [CarbonComponent::class], modules = [Carbon12Module::class])
interface CarbonDependencyComponent{

    fun getCarbonWithNeutron(): CarbonWithNeutron

}

@ScopeB // 这里不需要ScopeA，也能拿到 Carbon，证明子Component作用域是独立的
@Subcomponent(modules = [Carbon14Module::class])
interface CarbonSubComponent{
    fun getCarbonWithNeutron(): CarbonWithNeutron

}


fun main() {
    // 父Component 验证
    val carbonComponent = DaggerCarbonComponent.create()
    val carbon1 = carbonComponent.getCarbon()
    val carbon2 = carbonComponent.getCarbon()
    println(" 父Component 对象两次获取C元素是否相同: ${carbon1 === carbon2}")
    println("---------------------------------------------------------------------------")

    // 依赖父Component 的Component 验证
    val carbonDependencyComponent = DaggerCarbonDependencyComponent.builder().carbonComponent(carbonComponent).build()
    val carbonWithNeutron1 = carbonDependencyComponent.getCarbonWithNeutron()
    val carbonWithNeutron2 = carbonDependencyComponent.getCarbonWithNeutron()
    println(" 依赖父Component 的 Component 两次获取C元素是否相同: ${carbonWithNeutron1 === carbonWithNeutron2}")
    println(" 当前碳元素，原子数：${carbonWithNeutron1.carbon.atomCount}, 中子数: ${carbonWithNeutron1.neutronCount}")

    // 看看在不同的依赖Component 中获取父Component的对象是否相同（证明ScopeA作用域是否独立生效）
    val carbonDependencyComponent2 = DaggerCarbonDependencyComponent.builder().carbonComponent(carbonComponent).build()
    println(" 依赖父Component 的 Component 两次获取父Component中C元素是否相同: ${carbonWithNeutron1.carbon === carbonDependencyComponent2.getCarbonWithNeutron().carbon}")
    println("---------------------------------------------------------------------------")

    // 原子 Component 的子 Component
    val carbonSubComponent = carbonComponent.getCarbonSubComponent()
    val carbonWithNeutron3 = carbonSubComponent.getCarbonWithNeutron()
    val carbonWithNeutron4 = carbonSubComponent.getCarbonWithNeutron()
    println(" 父Component 的 子Component 两次获取C元素是否相同: ${carbonWithNeutron3 === carbonWithNeutron4}")
    println(" 当前碳元素，原子数：${carbonWithNeutron3.carbon.atomCount}, 中子数: ${carbonWithNeutron3.neutronCount}")

    val carbonSubComponent2 = carbonComponent.getCarbonSubComponent()
    println(" 父Component 两次获取子Component 是否相同: ${carbonSubComponent === carbonSubComponent2}") // false


    println("---------------------------------------------------------------------------")
    // 依赖原子数Component 与 子Component 的Carbon验证是否为同一对象
    println(" 依赖父Component的Component 与 子Component 两次获取父Component的C元素是否相同: ${carbonWithNeutron1.carbon === carbonSubComponent.getCarbonWithNeutron().carbon}")

}


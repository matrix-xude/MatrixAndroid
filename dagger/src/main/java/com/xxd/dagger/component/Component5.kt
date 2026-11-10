package com.xxd.dagger.component

import dagger.Component
import dagger.Module
import dagger.Provides
import dagger.Subcomponent
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/7
 *    desc   : 子组件机制（Subcomponent）与继承图谱
 *
 *    【说明】：
 *    Subcomponent 是 Dagger 中建立“父子组件继承关系”的核心方式。
 *
 *    【与 Component Dependencies 的对比】：
 *    1. 图谱自动继承：
 *       Subcomponent 会**自动继承父组件依赖图谱中的所有依赖对象**，父组件完全**不需要**显式声明 Provision 暴露方法。
 *    2. 深度绑定：
 *       Subcomponent 的依赖图谱是父组件依赖图谱的扩展。
 *    3. 声明与创建方式：
 *       - 使用 `@Subcomponent` 标注子组件接口。
 *       - 在父 Component 中直接定义返回 Subcomponent（或其 Factory）的方法。
 */

// 父组件提供的全局依赖
class SharedLogger(val tag: String)

// 页面/子组件特有的依赖，构造函数中依赖了父组件提供的 SharedLogger
class PagePresenter @Inject constructor(val logger: SharedLogger) {
    fun render() = println("[Subcomponent Presenter] 使用父组件 Logger Tag: ${logger.tag}")
}

@Module
class ParentModule {
    @Provides
    fun provideLogger(): SharedLogger = SharedLogger("AppGlobalLogger")
}

// ---------------- 1. 使用 @Subcomponent 声明子组件 ----------------
@Subcomponent
interface PageSubcomponent {
    fun getPresenter(): PagePresenter
}

// ---------------- 2. 父组件声明获取 Subcomponent 的工厂方法 ----------------
@Component(modules = [ParentModule::class])
interface ParentComponent {
    // 父组件内部声明返回 Subcomponent 的工厂方法
    // 【注意】：父组件中不需要写 `fun getLogger(): SharedLogger`！子组件天然可访问父组件依赖图谱中的所有对象。
    fun newPageSubcomponent(): PageSubcomponent
}

fun main() {
    // 1. 创建父组件
    val parentComp = DaggerParentComponent.create()

    // 2. 通过父组件的方法直接创建子组件
    val pageSubcomp = parentComp.newPageSubcomponent()

    // 3. 子组件成功拿到继承了父组件 Logger 的 Presenter 对象
    pageSubcomp.getPresenter().render()
}

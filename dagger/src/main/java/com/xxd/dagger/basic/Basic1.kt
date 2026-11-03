package com.xxd.dagger.basic

import dagger.Component
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/3
 *    desc   : dragger2 最基础入门使用
 *              1. @Inject 作用域构造函数：告诉 Dagger “如果有人要这个类，可以通过这个构造函数来实例化它”
 *              2. @Component ： 接口定义。连接 @Module 和 @Inject， 构建完整的依赖有向无环图（DAG
 *
 *
 *    执行 ./gradlew :dagger:kspKotlin  可以在 build/generated 下看到具体的生产代码，dragger生成的java代码，
 *    执行 ./gradlew :dagger:assemble 可以看到完整代码，classes 下都是反编译后的代码
 */

// 1. 无依赖的类
class CPU @Inject constructor(){
    fun calc() = "CPU 运算中"
}

// 2. 有依赖的类：依赖 CPU
class Computer @Inject constructor(val cpu: CPU) {
    fun run() = cpu.calc()
}

// 3. 对外暴露的组件入口
@Component
interface ComputerBox {
    fun getComputer(): Computer
}

fun main() {
    val computer = DaggerComputerBox.create().getComputer()
    println(computer.cpu)
}
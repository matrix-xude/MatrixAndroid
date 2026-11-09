package com.xxd.dagger.consumer

import dagger.Component
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/8
 *    desc   : 需求方（Consumer）模式 1：构造函数注入（Constructor Injection）
 *
 *    【说明】：
 *    构造函数注入是 Dagger 2 中最标准、最推荐的依赖消费方式。
 *
 *    【核心特点与优势】：
 *    1. 双重身份：
 *       被 `@Inject constructor(...)` 标记的类，既是依赖的“需求方”（消费构造函数形参中的依赖），
 *       同时也向 Dagger 注册了自身的创建规则（成为其他类的“供给方”）。
 *    2. 不可变性（Immutability）：
 *       依赖可以通过 `val` 关键字声明为不可变的私有/只读属性，保障线程安全与封装性。
 *    3. 易于单元测试：
 *       由于依赖均在构造函数中显式要求，在单测时无需启动 Dagger 容器，直接手动 `new OrderService(mockRepo)` 即可。
 *    4. 编译期依赖链校验：
 *       Dagger 在编译期会自动对构造函数的参数进行拓扑排序与环形依赖校验（Cyclic Dependency Check）。
 */

// 1. 被依赖的基础类
class OrderRepository @Inject constructor() {
    fun fetchOrder(id: String) = "OrderData(id=$id, status=SUCCESS)"
}

// 2. 构造函数注入的需求方（Consumer）：在构造函数参数中声明依赖
class OrderService @Inject constructor(
    private val repository: OrderRepository,
) {
    fun processOrder(orderId: String) {
        val data = repository.fetchOrder(orderId)
        println("[OrderService] 构造注入成功，处理订单: $data")
    }
}

// 3. Component 桥梁
@Component
interface OrderComponent {
    fun getOrderService(): OrderService
}

fun main() {
    val orderService = DaggerOrderComponent.create().getOrderService()
    orderService.processOrder("ORDER_88888")
}

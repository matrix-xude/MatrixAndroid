package com.xxd.dagger.consumer

import dagger.Component
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import javax.inject.Inject

/**
 *    author : xxd
 *    date   : 2026/11/8
 *    desc   : 需求方（Consumer）模式 4：辅助注入（@AssistedInject 与 @AssistedFactory）
 *
 *    【说明】：
 *    当需求方对象的构造函数中，**既需要 Dagger 容器自动提供的依赖**（如 Repository、Config），
 *    **又需要运行时动态传入的变量**（如 Intent 中的 userId、页面位置 position 等）时，
 *    标准的 `@Inject constructor` 无法直接满足需求，此时使用 Dagger 提供的辅助注入机制。
 *
 *    【三要素与工作流程】：
 *    1. @AssistedInject：
 *       标记在需求方对象的构造函数上（替代普通的 @Inject）。
 *    2. @Assisted：
 *       标记在构造函数中需要运行时动态传入的参数上。
 *    3. @AssistedFactory：
 *       定义一个抽象工厂接口，内部包含一个 `create` 方法（参数必须匹配所有被 @Assisted 标注的字段，返回需求方实例）。
 *    4. Component 只需要声明暴露该 @AssistedFactory 接口，外部获取 Factory 后传入运行时参数即可完成构建。
 */

// 1. Dagger 容器自动提供的依赖项
class PaymentRepository @Inject constructor() {
    fun pay(userId: String, amount: Double) = "用户 $userId 成功支付 ￥$amount"
}

// 2. 需求方类：使用 @AssistedInject，将运行时参数标记为 @Assisted
class PaymentViewModel @AssistedInject constructor(
    private val repository: PaymentRepository, // Dagger 图谱提供的静态依赖
    @Assisted val userId: String,               // 运行时动态参数 1
    @Assisted val amount: Double,               // 运行时动态参数 2
) {
    fun executePayment() {
        val result = repository.pay(userId, amount)
        println("[PaymentViewModel] 执行成功 -> $result")
    }
}

// 3. 定义 AssistedFactory 工厂接口
@AssistedFactory
interface PaymentViewModelFactory {
    // 方法入参必须匹配所有被 @Assisted 标记的参数
    fun create(userId: String, amount: Double): PaymentViewModel
}

// 4. Component 对外提供工厂接口
@Component
interface PaymentComponent {
    fun getViewModelFactory(): PaymentViewModelFactory
}

fun main() {
    val comp = DaggerPaymentComponent.create()

    // 1. 从 Component 拿到 Dagger 自动生成的 ViewModel 工厂
    val factory = comp.getViewModelFactory()

    // 2. 运行时传入具体参数（USER_999, 199.0）动态创建 ViewModel 实例
    val viewModel = factory.create(userId = "USER_999", amount = 199.0)
    viewModel.executePayment()
}

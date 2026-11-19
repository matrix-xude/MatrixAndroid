package com.xxd.compose.structure

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Navigation 注册graph封装，不包含第三方库，纯kotlin实现分散注册
 */

// 1. 路由标记接口
interface NavRoute

// 2. 导航指令
sealed interface NavigationCommand {

    // 导航到具体页面
    data class NavigateTo(
        val route: NavRoute,
        val popUpToRoute: NavRoute? = null,
        val inclusive: Boolean = false,
        val singleTop: Boolean = true
    ) : NavigationCommand

    // 返回上一页
    data object NavigateUp : NavigationCommand

    // 带返回值的退栈指令（支持一次回传多个键值对）
    data class PopBackWithResult(
        val results: Map<String, Any?>
    ) : NavigationCommand
}

// 3. 全局导航调度器（纯 Kotlin 单例，任何地方可直接调用）
object AppNavigator {
    private val _commands = Channel<NavigationCommand>(Channel.BUFFERED)
    val commands = _commands.receiveAsFlow()

    fun navigateTo(
        route: NavRoute,
        popUpToRoute: NavRoute? = null,
        inclusive: Boolean = false,
        singleTop: Boolean = true
    ) {
        _commands.trySend(
            NavigationCommand.NavigateTo(route, popUpToRoute, inclusive, singleTop)
        )
    }

    fun navigateUp() {
        _commands.trySend(NavigationCommand.NavigateUp)
    }

    fun popBackWithResult(results: Map<String, Any?>) {
        _commands.trySend(NavigationCommand.PopBackWithResult(results))
    }

    // 便捷方法：回传单个结果并关闭当前页
    fun popBackWithResult(key: String, value: Any?) {
        _commands.trySend(NavigationCommand.PopBackWithResult(mapOf(key to value)))
    }
}

// 4. 分散注册契约（带 NavGraphBuilder 接收者，保持原生 DSL 体验）
fun interface FeatureNavGraph {
    fun NavGraphBuilder.register(navController: NavController)
}
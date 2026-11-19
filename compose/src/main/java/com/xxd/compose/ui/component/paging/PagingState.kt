package com.xxd.compose.ui.component.paging

import androidx.compose.runtime.Immutable

/**
 *    author : xxd
 *    date   : 2026/11/20
 *    desc   : 底层：分页与页面状态模型 (Pure State)
 *             纯 Kotlin/Compose 不可变状态定义，零 UI 渲染
 */

/**
 * 列表底部“加载更多”状态机
 */
@Immutable
sealed interface LoadMoreState {
    /** 空闲态：允许下次滑到预加载阈值时触发加载更多 */
    data object Idle : LoadMoreState

    /** 加载中：展示加载 Footer，拦截重复触发 */
    data object Loading : LoadMoreState

    /** 加载失败：停止自动触发，展示错误 Footer 等待用户点击重试 */
    data class Error(
        val message: String? = null,
        val throwable: Throwable? = null
    ) : LoadMoreState

    /** 没有更多数据：展示底线提示，不再触发加载更多 */
    data object NoMore : LoadMoreState
}

/**
 * 整页多态展示状态机（对应 BRVAH EmptyView 及常见首屏状态切换）
 */
@Immutable
sealed interface PageState {
    /** 首屏加载中 */
    data object Loading : PageState

    /** 空数据占位 */
    data object Empty : PageState

    /** 首屏加载异常 */
    data class Error(
        val message: String? = null,
        val throwable: Throwable? = null
    ) : PageState

    /** 正常展示列表内容 */
    data object Content : PageState
}

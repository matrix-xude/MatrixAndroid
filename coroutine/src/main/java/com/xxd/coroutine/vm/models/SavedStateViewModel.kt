package com.xxd.coroutine.vm.models

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

/**
 *    author : xxd
 *    date   : 2026/5/25
 *    desc   : 带有 SavedStateHandle 参数的 ViewModel，功能有2：
 *              1. 传入的参数（Intent.extras 或 NavBackStackEntry.arguments）会自动注入到该页面的 SavedStateHandle 中
 *              2. 该数据会持久化到 onSaveInstanceState 中
 */
class SavedStateViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    // 方式 1：StateFlow（推荐给 UI 监听）
    val nameState: StateFlow<String> = savedStateHandle.getStateFlow("name", "Default")

    // 方式 2：直接 get（只拿当前那一瞬间的值）, 并且保存进 onSaveInstanceState，在Activity销毁后也能恢复
    var query: String
        get() = savedStateHandle["query"] ?: ""
        set(value) {
            savedStateHandle["query"] = value
        }

    // 主动清理,因为Intent传入的IPC通信数据时临时的，整个程序有 Activity/Fragment/ViewModel 共享这 1MB 的IPC通信内存，所以大数据应该主动清理
    val oneTimeToken: String? = savedStateHandle.remove("temp_token")

    fun testCall() {
        // 直接 get（只拿当前那一瞬间的值）
        val age = savedStateHandle.get<Int>("age") ?: 0


        println("SavedStateViewModel: testCall invoked, name: ${nameState.value}, age: $age")

        // 如果此后执行了：
        // savedStateHandle["age"] = 25
        // 那么上面变量 age 依然是 0，而 nameState 则会发射新值。
    }
}
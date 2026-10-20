package com.xxd.compose.ui.effect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/10/20
 *    desc   : compose中副作用 (8大副作用总结):
 *             1. LaunchedEffect: 在组合期间运行挂起函数
 *             2. rememberCoroutineScope: 在组合之外（如事件回调中）启动协程
 *             3. SideEffect: 每次成功重组后执行，同步状态至非 Compose 对象
 *             4. DisposableEffect: 需要清理工作的副作用（处理生命周期/注销监听）
 *             5. produceState: 将异步非 Compose 数据源转换为 Compose State
 *             6. rememberUpdatedState: 保持副作用内部引用到值的最新状态而不重启副作用
 *             7. derivedStateOf: 派生状态，减少不必要的重组
 *             8. snapshotFlow: 将 Compose State 对象转换为 Kotlin Flow
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SideEffectAPIScreen() {
    var userId by remember { mutableStateOf("123") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text("Compose Side Effects Demo") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. LaunchedEffect 示例
            // 用于在组合期间运行挂起函数。当 key 改变时，旧的协程会被取消，并在新的 key 下启动新的协程。
            // 常见场景：网络请求、页面曝光统计、显示 Snackbar 等。
            LaunchedEffect(userId) {
                // 模拟根据 userId 加载数据
                snackbarHostState.showSnackbar("加载用户 $userId 的数据...")
            }

            // 2. rememberCoroutineScope 示例
            // 用于在组合之外（例如点击事件、回调中）启动协程。
            // 因为 LaunchedEffect 只能在组合内部运行，而事件回调不在组合上下文中，需要用 rememberCoroutineScope 获取 Scope。
            Button(onClick = {
                scope.launch {
                    snackbarHostState.showSnackbar("点击了按钮，手动触发协程操作")
                }
            }) {
                Text("RememberCoroutineScope 触发")
            }

            // 3. SideEffect 示例
            // 每次成功重组（recomposition）后都会执行。
            // 用于将 Compose 的状态发布给非 Compose 对象（如第三方分析 SDK、分析埋点、更新外部变量等）。
            SideEffect {
                // 模拟将当前 userId 同步给外部非 Compose 分析工具
                println("Analytics Tracker: Current userId is $userId")
            }

            // 4. DisposableEffect 示例
            // 当 key 改变或 Composable 离开组合（Disposed）时，需要进行清理工作（如注销监听器、移除生命周期观察者等）。
            var showLifecycleEffect by remember { mutableStateOf(true) }
            if (showLifecycleEffect) {
                DisposableEffect(Unit) {
                    println("DisposableEffect: 注册监听器 / 资源初始化")
                    onDispose {
                        println("DisposableEffect: 清理资源 / 注销监听器")
                    }
                }
            }

            // 5. produceState 示例
            // 将非 Compose 的异步数据源（如 Flow、回调等）转换为 Compose 的 State<T>。
            // 内部会自动维护协程并在 Composable 离开时取消。
            val networkData by produceState(initialValue = "Loading...") {
                // 模拟异步获取网络数据
                kotlinx.coroutines.delay(1000)
                value = "Network Data Loaded successfully"
            }
            Text("produceState 结果: $networkData")

            // 6. rememberUpdatedState 示例
            // 当一个副作用（如 LaunchedEffect）需要引用某个状态，但又不希望当该状态改变时重启副作用时使用。
            // 它会记住最新值的引用，确保在协程或长期运行的副作用内部读取到的是最新值，而不会触发副作用的重新执行。
            var timeoutMessage by remember { mutableStateOf("超时提示：默认") }
            val currentMessage by rememberUpdatedState(timeoutMessage)

            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                // 即使 timeoutMessage 在 2 秒内发生了改变，这里读取到的也会是更新后的最新值
                println("rememberUpdatedState 演示: $currentMessage")
            }

            // 7. derivedStateOf 示例
            // 当某个状态变化频繁，但我们只关心由其导出的计算结果是否变化时使用，可避免不必要的重组。
            val listState = rememberLazyListState()
            val showButton by remember {
                derivedStateOf {
                    listState.firstVisibleItemIndex > 0
                }
            }

            // 8. snapshotFlow 示例
            // 将 Compose 的 State 对象转换为 Kotlin Flow，以便使用 Flow 的操作符（如 collect, debounce, distinctUntilChanged 等）。
            LaunchedEffect(listState) {
                snapshotFlow { listState.firstVisibleItemIndex }
                    .distinctUntilChanged()
                    .collect { index ->
                        println("snapshotFlow: 当前列表第一项索引变化为 $index")
                    }
            }

            // 简单的懒加载列表用于演示 derivedStateOf 和 snapshotFlow
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    items(50) { index ->
                        Text("List item #$index", modifier = Modifier.padding(8.dp))
                    }
                }
                if (showButton) {
                    Button(
                        onClick = {
                            scope.launch {
                                listState.animateScrollToItem(0)
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
                    ) {
                        Text("回到顶部")
                    }
                }
            }
        }
    }
}

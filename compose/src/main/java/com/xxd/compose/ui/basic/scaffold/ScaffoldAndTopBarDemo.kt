package com.xxd.compose.ui.basic.scaffold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoOptionSelector
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 Scaffold 脚手架与 4 种 TopAppBar（含滑动折叠 scrollBehavior）演示
 */

private enum class TopBarStyle(val label: String) {
    Small("TopAppBar"),
    CenterAligned("CenterAligned"),
    Medium("MediumTopAppBar"),
    Large("LargeTopAppBar"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScaffoldAndTopBarDemoScreen() {
    var topBarStyle by remember { mutableStateOf(TopBarStyle.Medium) }
    var itemCount by remember { mutableIntStateOf(20) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 滑动折叠行为：exitUntilCollapsed 在上滑时先折叠标题栏再滚列表，下滑时展开
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        scrolledContainerColor = MaterialTheme.colorScheme.primaryContainer,
    )
    // 因为外层 NavTabContainerScreen 已经消耗了 statusBarsPadding，这里将 insets 置空避免顶部双重留白
    val zeroInsets = WindowInsets(0, 0, 0, 0)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            // 关键：必须将 scrollBehavior.nestedScrollConnection 绑定到 Scaffold 或外层容器，TopAppBar 才能感知列表滑动
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = zeroInsets,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            val navIcon: @Composable () -> Unit = {
                IconButton(onClick = {
                    scope.launch { snackbarHostState.showSnackbar("点击了左上角返回图标") }
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
            }
            val actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                IconButton(onClick = {
                    scope.launch { snackbarHostState.showSnackbar("点击了搜索") }
                }) {
                    Icon(Icons.Default.Search, contentDescription = "搜索")
                }
                IconButton(onClick = {
                    scope.launch { snackbarHostState.showSnackbar("点击了收藏") }
                }) {
                    Icon(Icons.Default.Favorite, contentDescription = "收藏")
                }
            }

            when (topBarStyle) {
                TopBarStyle.Small -> TopAppBar(
                    title = { Text("TopAppBar") },
                    navigationIcon = navIcon,
                    actions = actions,
                    colors = colors,
                    windowInsets = zeroInsets,
                    scrollBehavior = scrollBehavior,
                )

                TopBarStyle.CenterAligned -> CenterAlignedTopAppBar(
                    title = { Text("CenterAligned") },
                    navigationIcon = navIcon,
                    actions = actions,
                    colors = colors,
                    windowInsets = zeroInsets,
                    scrollBehavior = scrollBehavior,
                )

                TopBarStyle.Medium -> MediumTopAppBar(
                    title = { Text("MediumTopAppBar（上滑折叠）") },
                    navigationIcon = navIcon,
                    actions = actions,
                    colors = colors,
                    windowInsets = zeroInsets,
                    scrollBehavior = scrollBehavior,
                )

                TopBarStyle.Large -> LargeTopAppBar(
                    title = { Text("LargeTopAppBar（上滑折叠）") },
                    navigationIcon = navIcon,
                    actions = actions,
                    colors = colors,
                    windowInsets = zeroInsets,
                    scrollBehavior = scrollBehavior,
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    itemCount++
                    scope.launch {
                        snackbarHostState.showSnackbar("新增一条记录，当前共 $itemCount 条")
                    }
                },
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增")
            }
        },
    ) { innerPadding ->
        // 关键：内容区域必须消费 Scaffold 回调的 innerPadding，防止内容被 TopAppBar 或 FAB 遮挡
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    DemoOptionSelector(
                        label = "切换 TopAppBar 风格（上下滑动列表观察折叠）",
                        options = TopBarStyle.entries.map { it.label to it },
                        selected = topBarStyle,
                        onSelected = { topBarStyle = it },
                    )
                }
            }
            items(itemCount) { index ->
                ListItem(
                    headlineContent = { Text("列表项 #${index + 1}") },
                    supportingContent = { Text("Scaffold innerPadding 与 NestedScroll 联动示例") },
                )
            }
        }
    }
}

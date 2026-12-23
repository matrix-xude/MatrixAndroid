package com.xxd.compose.ui.basic.feedback

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard
import kotlinx.coroutines.launch

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : ModalBottomSheet 底部弹窗、Snackbar 轻提示与 TooltipBox（Plain / Rich）演示
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetAndSnackbarDemoScreen() {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    var showBottomSheet by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("点击下方按钮体验底部弹窗、Snackbar 或长按 Tooltip") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = feedbackText,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )

            // 1. ModalBottomSheet 底部抽屉弹窗
            DemoSectionCard(
                title = "1. ModalBottomSheet（底部半屏弹窗）",
                description = "自带顶部拖拽指示条、手势下滑关闭，可配合 ListItem 快速构建分享面板或选项菜单。",
            ) {
                Button(onClick = { showBottomSheet = true }) {
                    Text("弹出 ModalBottomSheet")
                }
            }

            // 2. Snackbar + SnackbarHost 轻提示
            DemoSectionCard(
                title = "2. Snackbar & SnackbarHost（带 Action 回调）",
                description = "通过 SnackbarHostState.showSnackbar() 在协程中挂起展示，可判断用户点击了 Action 还是自动消失。",
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "已移入回收站",
                                    actionLabel = "撤销",
                                    withDismissAction = true,
                                    duration = SnackbarDuration.Short,
                                )
                                feedbackText = when (result) {
                                    SnackbarResult.ActionPerformed -> "Snackbar：用户点击了【撤销】"
                                    SnackbarResult.Dismissed -> "Snackbar：提示已关闭"
                                }
                            }
                        },
                    ) {
                        Text("弹出带撤销 Snackbar")
                    }
                }
            }

            // 3. TooltipBox（PlainTooltip / RichTooltip）
            DemoSectionCard(
                title = "3. TooltipBox（PlainTooltip & RichTooltip）",
                description = "长按按钮（或点击主动调用 tooltipState.show()）弹出气泡说明。",
            ) {
                val plainTooltipState = rememberTooltipState()
                val richTooltipState = rememberTooltipState(isPersistent = true)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            positioning = TooltipAnchorPosition.Above,
                        ),
                        tooltip = {
                            PlainTooltip { Text("这是简洁的 PlainTooltip 提示") }
                        },
                        state = plainTooltipState,
                    ) {
                        OutlinedButton(
                            onClick = { scope.launch { plainTooltipState.show() } },
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null)
                            Text(" PlainTooltip")
                        }
                    }

                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                            positioning = TooltipAnchorPosition.Above,
                        ),
                        tooltip = {
                            RichTooltip(
                                title = { Text("RichTooltip 标题") },
                                action = {
                                    TextButton(onClick = { richTooltipState.dismiss() }) {
                                        Text("知道了")
                                    }
                                },
                            ) {
                                Text("RichTooltip 支持标题、详细说明文本和交互按钮。")
                            }
                        },
                        state = richTooltipState,
                    ) {
                        OutlinedButton(
                            onClick = { scope.launch { richTooltipState.show() } },
                        ) {
                            Text("RichTooltip")
                        }
                    }
                }
            }
        }

        // 将 SnackbarHost 悬浮在页面底部（在完整页面中通常直接交给 Scaffold.snackbarHost）
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
        )
    }

    // ModalBottomSheet 弹窗内容
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = "分享到",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                val sheetItems = listOf(
                    Triple("复制链接", "生成可分享的短链接", Icons.Default.Link),
                    Triple("保存海报", "导出当前页面为高清图片", Icons.Default.PhotoCamera),
                    Triple("系统分享", "调用 Android 原生分享面板", Icons.Default.Share),
                )
                sheetItems.forEach { (title, desc, icon) ->
                    ListItem(
                        headlineContent = { Text(title) },
                        supportingContent = { Text(desc) },
                        leadingContent = { Icon(icon, contentDescription = null) },
                        modifier = Modifier.clickable {
                            feedbackText = "ModalBottomSheet：选择了【$title】"
                            // 先平滑收起动画，再移除组合
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                if (!sheetState.isVisible) {
                                    showBottomSheet = false
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

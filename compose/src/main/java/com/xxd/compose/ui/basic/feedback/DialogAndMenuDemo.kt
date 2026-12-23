package com.xxd.compose.ui.basic.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : AlertDialog、BasicAlertDialog 与 DropdownMenu 弹窗菜单演示
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogAndMenuDemoScreen() {
    var showAlertDialog by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var actionResult by remember { mutableStateOf("尚未触发操作") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "最近操作结果：$actionResult",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        // 1. AlertDialog 标准对话框
        DemoSectionCard(
            title = "1. AlertDialog（标准 Material3 确认对话框）",
            description = "内置 icon / title / text / confirmButton / dismissButton 插槽，符合 Material3 规范。",
        ) {
            Button(onClick = { showAlertDialog = true }) {
                Text("打开 AlertDialog")
            }
        }

        // 2. BasicAlertDialog 自定义弹窗
        DemoSectionCard(
            title = "2. BasicAlertDialog（完全自定义弹窗内容）",
            description = "不带默认标题/按钮布局，直接用 Surface 承载自定义内容，适合广告卡片、输入弹窗等场景。",
        ) {
            OutlinedButton(onClick = { showCustomDialog = true }) {
                Text("打开 BasicAlertDialog")
            }
        }

        // 3. DropdownMenu 下拉菜单
        DemoSectionCard(
            title = "3. DropdownMenu（锚点下拉菜单）",
            description = "将触发按钮和 DropdownMenu 放在同一个 Box 内，菜单会自动锚定在触发组件附近弹出。",
        ) {
            Box {
                OutlinedButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = null)
                    Text("展开菜单")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("编辑") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            actionResult = "DropdownMenu：点击了编辑"
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("分享") },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            actionResult = "DropdownMenu：点击了分享"
                        },
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            actionResult = "DropdownMenu：点击了删除"
                        },
                    )
                }
            }
        }
    }

    // 标准 AlertDialog
    if (showAlertDialog) {
        AlertDialog(
            onDismissRequest = { showAlertDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
            title = { Text("确认删除草稿？") },
            text = { Text("删除后将无法恢复当前未保存的编辑内容，确定继续吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAlertDialog = false
                        actionResult = "AlertDialog：点击了确认"
                    },
                ) {
                    Text("确认删除")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAlertDialog = false
                        actionResult = "AlertDialog：点击了取消"
                    },
                ) {
                    Text("取消")
                }
            },
        )
    }

    // 自定义 BasicAlertDialog
    if (showCustomDialog) {
        BasicAlertDialog(onDismissRequest = { showCustomDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("自定义 BasicAlertDialog", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "这里可以完全自由地编写任意布局结构，不再受限为单一 title + text 样式。",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { showCustomDialog = false }) {
                            Text("关闭")
                        }
                        Button(
                            onClick = {
                                showCustomDialog = false
                                actionResult = "BasicAlertDialog：点击了知道了"
                            },
                        ) {
                            Text("知道了")
                        }
                    }
                }
            }
        }
    }
}

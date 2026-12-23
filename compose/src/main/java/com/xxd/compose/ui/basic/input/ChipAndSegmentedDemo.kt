package com.xxd.compose.ui.basic.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 Chip 四件套与 SegmentedButton（单选/多选分段按钮）演示
 */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChipAndSegmentedDemoScreen() {
    var assistHint by remember { mutableStateOf("点击 AssistChip 或 SuggestionChip 查看反馈") }
    var filterSelected by remember { mutableStateOf(true) }
    var showInputChip by remember { mutableStateOf(true) }

    // 分段按钮状态
    val singleOptions = remember { listOf("日", "周", "月") }
    var singleSelectedIndex by remember { mutableIntStateOf(0) }

    val multiOptions = remember { listOf("加粗", "斜体", "下划线") }
    val multiChecked = remember { mutableStateListOf(true, false, false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Chip 四件套
        DemoSectionCard(
            title = "1. Chip 四件套（Assist / Filter / Input / Suggestion）",
            description = "Material3 按语义区分 4 种 Chip：辅助操作、筛选开关、可删除输入标签、推荐词。",
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AssistChip(
                    onClick = { assistHint = "触发 AssistChip：添加到日程" },
                    label = { Text("AssistChip") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Event,
                            contentDescription = null,
                            modifier = Modifier.size(AssistChipDefaults.IconSize),
                        )
                    },
                )

                FilterChip(
                    selected = filterSelected,
                    onClick = { filterSelected = !filterSelected },
                    label = { Text("FilterChip") },
                    leadingIcon = if (filterSelected) {
                        {
                            Icon(
                                Icons.Default.Done,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
                )

                if (showInputChip) {
                    InputChip(
                        selected = true,
                        onClick = { showInputChip = false },
                        label = { Text("InputChip (点我关闭)") },
                        avatar = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(InputChipDefaults.AvatarSize),
                            )
                        },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "移除",
                                modifier = Modifier.size(InputChipDefaults.AvatarSize),
                            )
                        },
                    )
                } else {
                    AssistChip(
                        onClick = { showInputChip = true },
                        label = { Text("恢复 InputChip") },
                    )
                }

                SuggestionChip(
                    onClick = { assistHint = "触发 SuggestionChip：自动填充推荐词" },
                    label = { Text("SuggestionChip") },
                )
            }

            Text(
                text = assistHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        // 2. SingleChoiceSegmentedButtonRow 单选分段按钮
        DemoSectionCard(
            title = "2. SingleChoiceSegmentedButtonRow（单选分段按钮）",
            description = "用于紧凑的互斥视图切换，通过 SegmentedButtonDefaults.itemShape 自动处理首尾圆角。",
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                singleOptions.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = index == singleSelectedIndex,
                        onClick = { singleSelectedIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = singleOptions.size,
                        ),
                    ) {
                        Text(label)
                    }
                }
            }
            Text(
                text = "当前周期：${singleOptions[singleSelectedIndex]}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        // 3. MultiChoiceSegmentedButtonRow 多选分段按钮
        DemoSectionCard(
            title = "3. MultiChoiceSegmentedButtonRow（多选分段按钮）",
            description = "支持同时选中多个选项，常见于富文本格式工具栏或属性多选。",
        ) {
            MultiChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                multiOptions.forEachIndexed { index, label ->
                    SegmentedButton(
                        checked = multiChecked[index],
                        onCheckedChange = { multiChecked[index] = it },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = multiOptions.size,
                        ),
                    ) {
                        Text(label)
                    }
                }
            }
            val selectedText = multiOptions.filterIndexed { i, _ -> multiChecked[i] }
                .ifEmpty { listOf("无") }
                .joinToString("、")
            Text(
                text = "已启用样式：$selectedText",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

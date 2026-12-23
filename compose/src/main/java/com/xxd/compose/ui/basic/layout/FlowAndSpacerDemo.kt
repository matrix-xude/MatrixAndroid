package com.xxd.compose.ui.basic.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xxd.compose.ui.basic.DemoOptionSelector
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : FlowRow 流式布局、BoxWithConstraints 响应式约束布局与 Spacer 占位演示
 */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowAndSpacerDemoScreen() {
    var maxItemsPerRow by remember { mutableIntStateOf(Int.MAX_VALUE) }
    var simulatedWidthFraction by remember { mutableFloatStateOf(1f) }

    val tags = remember {
        listOf(
            "Jetpack Compose", "Material3", "Kotlin", "Coroutines",
            "Flow", "Navigation", "Hilt", "MVI", "State", "Modifier",
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. FlowRow 流式换行布局
        DemoSectionCard(
            title = "1. FlowRow（流式自动换行布局）",
            description = "当一行放不下子项时自动换行，常用于搜索历史、标签云；可通过 maxItemsInEachRow 限制每行最大个数。",
        ) {
            DemoOptionSelector(
                label = "maxItemsInEachRow",
                options = listOf(
                    "不限制" to Int.MAX_VALUE,
                    "最多 2 个" to 2,
                    "最多 3 个" to 3,
                ),
                selected = maxItemsPerRow,
                onSelected = { maxItemsPerRow = it },
            )

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                maxItemsInEachRow = maxItemsPerRow,
            ) {
                tags.forEach { tag ->
                    AssistChip(
                        onClick = {},
                        label = { Text(tag) },
                    )
                }
            }
        }

        // 2. BoxWithConstraints 响应式约束布局
        DemoSectionCard(
            title = "2. BoxWithConstraints（响应式尺寸适配）",
            description = "可在组合阶段读取父级传入的 maxWidth / maxHeight，根据可用空间切换横排或竖排布局。",
        ) {
            Text(
                text = "拖动滑块改变容器宽度比例：${(simulatedWidthFraction * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
            )
            Slider(
                value = simulatedWidthFraction,
                onValueChange = { simulatedWidthFraction = it },
                valueRange = 0.4f..1f,
            )

            // 通过 fillMaxWidth(simulatedWidthFraction) 模拟不同屏幕/容器宽度
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth(simulatedWidthFraction)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                    .padding(12.dp),
            ) {
                val availableWidth = maxWidth
                val isCompact = availableWidth < 240.dp
                if (isCompact) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("紧凑模式 (maxWidth=${availableWidth.value.toInt()}dp < 240dp)")
                        ResponsiveBadge("模块 A", Color(0xFF42A5F5))
                        ResponsiveBadge("模块 B", Color(0xFF66BB6A))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("宽屏模式 (maxWidth=${availableWidth.value.toInt()}dp >= 240dp)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResponsiveBadge("模块 A", Color(0xFF42A5F5), Modifier.weight(1f))
                            ResponsiveBadge("模块 B", Color(0xFF66BB6A), Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 3. Spacer 灵活留白占位
        DemoSectionCard(
            title = "3. Spacer（固定间距与弹性推开）",
            description = "Spacer 本身不绘制任何内容，结合 width/height 可做固定间距，结合 weight(1f) 可把两端元素推向边缘。",
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ResponsiveBadge("左1", Color(0xFF5C6BC0))
                Spacer(modifier = Modifier.width(12.dp))
                ResponsiveBadge("左2", Color(0xFF26A69A))
                // 使用 weight(1f) 吸收剩余所有水平空间，把右侧元素推到最右边
                Spacer(modifier = Modifier.weight(1f))
                ResponsiveBadge("靠右", Color(0xFFEF5350))
            }
        }
    }
}

@Composable
private fun ResponsiveBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

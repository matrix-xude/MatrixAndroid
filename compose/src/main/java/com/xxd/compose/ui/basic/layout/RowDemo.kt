package com.xxd.compose.ui.basic.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.ui.basic.DemoOptionSelector
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Row 水平线性布局基础属性与子项作用域演示
 */

private enum class RowArrangementType(val label: String, val arrangement: Arrangement.Horizontal) {
    Start("Start", Arrangement.Start),
    Center("Center", Arrangement.Center),
    End("End", Arrangement.End),
    SpaceBetween("SpaceBetween", Arrangement.SpaceBetween),
    SpaceAround("SpaceAround", Arrangement.SpaceAround),
    SpaceEvenly("SpaceEvenly", Arrangement.SpaceEvenly),
    SpacedBy("spacedBy(8.dp)", Arrangement.spacedBy(8.dp)),
}

private enum class RowAlignmentType(val label: String, val alignment: Alignment.Vertical) {
    Top("Top", Alignment.Top),
    CenterVertically("CenterVertically", Alignment.CenterVertically),
    Bottom("Bottom", Alignment.Bottom),
}

@Composable
fun RowDemoScreen() {
    var arrangementType by remember { mutableStateOf(RowArrangementType.Start) }
    var alignmentType by remember { mutableStateOf(RowAlignmentType.CenterVertically) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. 主轴（horizontalArrangement）与交叉轴（verticalAlignment）交互演示
        DemoSectionCard(
            title = "1. horizontalArrangement & verticalAlignment",
            description = "Row 主轴为水平方向，交叉轴为垂直方向。切换下方选项实时观察子项分布。",
        ) {
            DemoOptionSelector(
                label = "horizontalArrangement（主轴对齐与间距）",
                options = RowArrangementType.entries.map { it.label to it },
                selected = arrangementType,
                onSelected = { arrangementType = it },
            )

            DemoOptionSelector(
                label = "verticalAlignment（交叉轴对齐）",
                options = RowAlignmentType.entries.map { it.label to it },
                selected = alignmentType,
                onSelected = { alignmentType = it },
            )

            // 演示容器：固定高度 110.dp，方便观察不同高度子项在垂直交叉轴上的对齐差异
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                horizontalArrangement = arrangementType.arrangement,
                verticalAlignment = alignmentType.alignment,
            ) {
                RowSampleBlock("A", width = 48.dp, height = 36.dp, color = Color(0xFF42A5F5))
                RowSampleBlock("B", width = 56.dp, height = 64.dp, color = Color(0xFF66BB6A))
                RowSampleBlock("C", width = 44.dp, height = 48.dp, color = Color(0xFFFFA726))
            }
        }

        // 2. RowScope 专属修饰符：weight 权重分配
        DemoSectionCard(
            title = "2. RowScope.weight（按比例分配剩余空间）",
            description = "weight(fill = true) 会强制占满分配的宽度；weight(fill = false) 仅作为最大宽度上限。",
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF5C6BC0)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("weight(1f)", color = Color.White, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF26A69A)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("weight(2f)", color = Color.White, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEF5350)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("固定64", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        // 3. RowScope.align 与 alignByBaseline
        DemoSectionCard(
            title = "3. 子项独立对齐：align & alignByBaseline",
            description = "子项可通过 Modifier.align() 覆盖父级 verticalAlignment；不同字号文本可用 alignByBaseline() 实现底部基线对齐。",
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RowSampleBlock(
                    text = "Top",
                    width = 60.dp,
                    height = 30.dp,
                    color = Color(0xFF42A5F5),
                    modifier = Modifier.align(Alignment.Top),
                )
                RowSampleBlock(
                    text = "Center",
                    width = 68.dp,
                    height = 30.dp,
                    color = Color(0xFF66BB6A),
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
                RowSampleBlock(
                    text = "Bottom",
                    width = 68.dp,
                    height = 30.dp,
                    color = Color(0xFFFFA726),
                    modifier = Modifier.align(Alignment.Bottom),
                )
            }

            // alignByBaseline：金额/单位等不同字号混排时非常实用
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "¥",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    text = "199",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    text = ".90  (alignByBaseline 基线对齐)",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
    }
}

@Composable
private fun RowSampleBlock(
    text: String,
    width: Dp,
    height: Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(8.dp))
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}

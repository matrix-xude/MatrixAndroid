package com.xxd.compose.ui.basic.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
 *    desc   : Column 垂直线性布局基础属性与子项作用域演示
 */

private enum class ColumnArrangementType(val label: String, val arrangement: Arrangement.Vertical) {
    Top("Top", Arrangement.Top),
    Center("Center", Arrangement.Center),
    Bottom("Bottom", Arrangement.Bottom),
    SpaceBetween("SpaceBetween", Arrangement.SpaceBetween),
    SpaceAround("SpaceAround", Arrangement.SpaceAround),
    SpaceEvenly("SpaceEvenly", Arrangement.SpaceEvenly),
    SpacedBy("spacedBy(8.dp)", Arrangement.spacedBy(8.dp)),
}

private enum class ColumnAlignmentType(val label: String, val alignment: Alignment.Horizontal) {
    Start("Start", Alignment.Start),
    CenterHorizontally("CenterHorizontally", Alignment.CenterHorizontally),
    End("End", Alignment.End),
}

@Composable
fun ColumnDemoScreen() {
    var arrangementType by remember { mutableStateOf(ColumnArrangementType.Top) }
    var alignmentType by remember { mutableStateOf(ColumnAlignmentType.CenterHorizontally) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. 主轴（verticalArrangement）与交叉轴（horizontalAlignment）交互演示
        DemoSectionCard(
            title = "1. verticalArrangement & horizontalAlignment",
            description = "Column 主轴为垂直方向，交叉轴为水平方向。固定容器高度 220.dp 以直观观察各种排布。",
        ) {
            DemoOptionSelector(
                label = "verticalArrangement（主轴对齐与间距）",
                options = ColumnArrangementType.entries.map { it.label to it },
                selected = arrangementType,
                onSelected = { arrangementType = it },
            )

            DemoOptionSelector(
                label = "horizontalAlignment（交叉轴对齐）",
                options = ColumnAlignmentType.entries.map { it.label to it },
                selected = alignmentType,
                onSelected = { alignmentType = it },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(8.dp),
                verticalArrangement = arrangementType.arrangement,
                horizontalAlignment = alignmentType.alignment,
            ) {
                ColumnSampleBlock("Item 1", width = 100.dp, height = 34.dp, color = Color(0xFF42A5F5))
                ColumnSampleBlock("Item 2 (更宽)", width = 160.dp, height = 34.dp, color = Color(0xFF66BB6A))
                ColumnSampleBlock("Item 3", width = 120.dp, height = 34.dp, color = Color(0xFFFFA726))
            }
        }

        // 2. ColumnScope.weight 与子项独立 align
        DemoSectionCard(
            title = "2. ColumnScope.weight & 子项独立 align",
            description = "weight 按垂直方向分配剩余高度；子项 align() 可单独覆盖父级的 horizontalAlignment。",
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(0.55f)
                        .align(Alignment.Start)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF5C6BC0)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("weight(1f) + align(Start)", color = Color.White, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxWidth(0.75f)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF26A69A)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("weight(2f) + align(CenterHorizontally)", color = Color.White, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .fillMaxWidth(0.55f)
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEF5350)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("固定34dp + align(End)", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ColumnSampleBlock(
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
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
    }
}

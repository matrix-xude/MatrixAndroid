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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.xxd.compose.ui.basic.DemoOptionSelector
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Box 层叠容器基础属性、9宫格对齐、matchParentSize 与 zIndex 演示
 */

private enum class BoxAlignmentOption(val label: String, val alignment: Alignment) {
    TopStart("TopStart", Alignment.TopStart),
    TopCenter("TopCenter", Alignment.TopCenter),
    TopEnd("TopEnd", Alignment.TopEnd),
    CenterStart("CenterStart", Alignment.CenterStart),
    Center("Center", Alignment.Center),
    CenterEnd("CenterEnd", Alignment.CenterEnd),
    BottomStart("BottomStart", Alignment.BottomStart),
    BottomCenter("BottomCenter", Alignment.BottomCenter),
    BottomEnd("BottomEnd", Alignment.BottomEnd),
}

@Composable
fun BoxDemoScreen() {
    var boxAlignment by remember { mutableStateOf(BoxAlignmentOption.Center) }
    var bringBlueToTop by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. contentAlignment 九宫格默认对齐
        DemoSectionCard(
            title = "1. contentAlignment（9 宫格默认对齐）",
            description = "Box 类似 FrameLayout，子项默认按声明顺序自底向上层叠，未指定 Modifier.align() 的子项受 contentAlignment 控制。",
        ) {
            DemoOptionSelector(
                label = "选择 contentAlignment",
                options = BoxAlignmentOption.entries.map { it.label to it },
                selected = boxAlignment,
                onSelected = { boxAlignment = it },
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                contentAlignment = boxAlignment.alignment,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF42A5F5)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(boxAlignment.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 2. BoxScope.matchParentSize vs fillMaxSize
        DemoSectionCard(
            title = "2. BoxScope.matchParentSize（不撑大父容器）",
            description = "matchParentSize() 仅匹配其他子项测量出的 Box 最终尺寸，不会像 fillMaxSize() 那样强行撑满外部可用空间。",
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                // 背景层使用 matchParentSize，尺寸完全跟随下方的 Text，而不是占满整行
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.primaryContainer),
                )
                Text(
                    text = "我的尺寸决定 Box 大小，背景层 matchParentSize 刚好包住我",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        // 3. 子项独立 align 与 zIndex 调整绘制层级
        DemoSectionCard(
            title = "3. 子项独立 align & zIndex 层级控制",
            description = "默认后声明的子项覆盖在先声明的子项之上；使用 Modifier.zIndex() 可在不改代码顺序的情况下提升绘制层级。",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("提升蓝色方块 zIndex 到最上层", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = bringBlueToTop,
                    onCheckedChange = { bringBlueToTop = it },
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
            ) {
                // 先声明：默认在底层，开启开关后 zIndex=2 浮到最顶层
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .align(Alignment.Center)
                        .offset(x = (-24).dp, y = (-12).dp)
                        .zIndex(if (bringBlueToTop) 2f else 0f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF42A5F5)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Blue\nz=${if (bringBlueToTop) 2 else 0}", color = Color.White, fontSize = 12.sp)
                }

                // 后声明：默认 zIndex=0，但顺序在后所以覆盖在 Blue 上面
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .align(Alignment.Center)
                        .offset(x = 24.dp, y = 12.dp)
                        .zIndex(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFF7043)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Orange\nz=1", color = Color.White, fontSize = 12.sp)
                }

                // 角落角标，演示子项独立 align
                Text(
                    text = "TopEnd 角标",
                    color = Color.White,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF26A69A))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

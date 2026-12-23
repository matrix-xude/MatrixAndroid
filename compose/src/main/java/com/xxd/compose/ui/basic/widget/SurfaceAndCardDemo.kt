package com.xxd.compose.ui.basic.widget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
 *    desc   : Surface、Card 三种形态与 HorizontalDivider / VerticalDivider 演示
 */

@Composable
fun SurfaceAndCardDemoScreen() {
    var surfaceSelected by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Surface 基础容器
        DemoSectionCard(
            title = "1. Surface（Material 基础平面容器）",
            description = "统一处理背景色、自动匹配 LocalContentColor、圆角裁剪、阴影（shadowElevation）、色调抬升（tonalElevation）与点击水波纹。",
        ) {
            Surface(
                onClick = { surfaceSelected = !surfaceSelected },
                shape = RoundedCornerShape(12.dp),
                color = if (surfaceSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                tonalElevation = if (surfaceSelected) 6.dp else 2.dp,
                shadowElevation = if (surfaceSelected) 6.dp else 1.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (surfaceSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (surfaceSelected) "Surface：已选中（点击切换）" else "Surface：未选中（点击切换）",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "文字颜色会自动跟随 contentColorFor(color) 适配对比度。",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // 2. Card 三种形态对比
        DemoSectionCard(
            title = "2. Card / ElevatedCard / OutlinedCard",
            description = "Material3 提供填充、阴影抬升、描边三种标准卡片。",
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text(
                    text = "Filled Card（默认填充卡片，适合与背景区分层级）",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
            ) {
                Text(
                    text = "ElevatedCard（带阴影的抬升卡片）",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "OutlinedCard（细边框描边卡片，轻量清晰）",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        // 3. HorizontalDivider & VerticalDivider 分割线
        DemoSectionCard(
            title = "3. HorizontalDivider & VerticalDivider",
            description = "Material3 推荐使用 HorizontalDivider / VerticalDivider 替代旧版 Divider。",
        ) {
            Text("上方内容", style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Text("左侧项")
                VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                Text("中间项")
                VerticalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
                Text("右侧项")
            }
        }
    }
}

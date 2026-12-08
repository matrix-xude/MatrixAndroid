package com.xxd.compose.ui.animate.animatable

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 B：LazyItemScope.animateItem()
 *             底层每个列表项关联一个 LazyLayoutItemAnimation，
 *             内部独立持有 Animatable<IntOffset>（重排位移）与 Animatable<Float>（进出场透明度），
 *             在 placeWithLayer 中读取动画值，确保重排期间零重组。
 */

private data class DemoListItem(
    val id: Int,
    val title: String,
    val isEven: Boolean,
    val color: Color
)

@Composable
fun LazyAnimateItemDemo() {
    val palette = remember {
        listOf(
            Color(0xFFEF5350),
            Color(0xFF42A5F5),
            Color(0xFF66BB6A),
            Color(0xFFFFA726),
            Color(0xFFAB47BC),
            Color(0xFF26A69A)
        )
    }

    var nextId by remember { mutableIntStateOf(7) }
    var onlyEven by remember { mutableStateOf(false) }
    var rawItems by remember {
        mutableStateOf(
            (1..6).map { id ->
                DemoListItem(
                    id = id,
                    title = "Item #$id (${if (id % 2 == 0) "偶数" else "奇数"})",
                    isEven = id % 2 == 0,
                    color = palette[(id - 1) % palette.size]
                )
            }
        )
    }

    val displayItems = remember(rawItems, onlyEven) {
        if (onlyEven) rawItems.filter { it.isEven } else rawItems
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "LazyItemScope.animateItem() 必须配合稳定的 key 使用，涵盖新增淡入、删除淡出、排序/筛选重排位移。",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                val id = nextId++
                val newItem = DemoListItem(
                    id = id,
                    title = "Item #$id (${if (id % 2 == 0) "偶数" else "奇数"})",
                    isEven = id % 2 == 0,
                    color = palette[(id - 1) % palette.size]
                )
                // 插入到顶部，观察其余项平滑下移
                rawItems = listOf(newItem) + rawItems
            }) {
                Text("新增")
            }

            OutlinedButton(onClick = {
                if (rawItems.isNotEmpty()) {
                    rawItems = rawItems.shuffled()
                }
            }) {
                Text("随机排序")
            }

            FilterChip(
                selected = onlyEven,
                onClick = { onlyEven = !onlyEven },
                label = { Text(if (onlyEven) "仅看偶数" else "全部") }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 关键：提供唯一且稳定的 key，LazyLayoutItemAnimation 才能追踪同一 Item 的前后位置差
            items(
                items = displayItems,
                key = { it.id }
            ) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        // 关键 API：一次性配置进场淡入、重排位移、退场淡出三种动画规格
                        .animateItem(
                            fadeInSpec = tween(durationMillis = 300),
                            placementSpec = spring<IntOffset>(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            fadeOutSpec = tween(durationMillis = 250)
                        ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(item.color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${item.id}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(text = item.title, style = MaterialTheme.typography.bodyLarge)
                        }

                        OutlinedButton(onClick = {
                            rawItems = rawItems.filterNot { it.id == item.id }
                        }) {
                            Text("删除")
                        }
                    }
                }
            }
        }
    }
}

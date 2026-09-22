package com.xxd.compose.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.xxd.compose.data.FakeData
import com.xxd.compose.util.ColorUtil

/**
 *    author : xxd
 *    date   : 2026/9/22
 *    desc   : 学习时，尝试自定义一个瀑布流布局(垂直方向滑动）
 */

@Composable
fun MyStaggeredGridLayout(modifier: Modifier = Modifier, columnCount: Int = 2, content: @Composable () -> Unit) {
    Layout(
        content,
        modifier.verticalScroll(rememberScrollState())
    ) { measurables: List<Measurable>, constraints: Constraints ->

        require(columnCount > 1) {
            "columnCount must > 1"
        }
        // 不支持宽度无限的约束
        require(constraints.maxWidth != Constraints.Infinity) {
            "Infinity width not supported"
        }

        // 计算间距，瀑布流子项约束(演示Demo省去那些计算后 width <= 0的判断)
        val spacerHeight = 8.dp.roundToPx()
        val spacerWidth = 10.dp.roundToPx()
        val totalAvailableWidth = constraints.maxWidth - spacerWidth * (columnCount - 1)
        val itemWidth = totalAvailableWidth / columnCount
        val spacerRemainder = totalAvailableWidth % columnCount // 多余的px，分配给最后一列的间隙
        val itemConstraints = Constraints.fixedWidth(itemWidth)

        // 开始测量,使用同一约束
        val placeables = measurables.map {
            it.measure(itemConstraints)
        }

        // 计算子item在瀑布流里布局后的高度 (贪心算法)
        val columnHeights = IntArray(columnCount)
        val itemXPosition = IntArray(measurables.size)
        val itemYPosition = IntArray(measurables.size)

        placeables.forEachIndexed { index, placeable ->
            // 找到最新高度的columnIndex
            var shortestColumnIndex = 0
            var minHeight = columnHeights[0]
            for (i in 1 until columnCount) {
                if (columnHeights[i] < minHeight) {
                    minHeight = columnHeights[i]
                    shortestColumnIndex = i
                }
            }

            // 更新瀑布流数组
            columnHeights[shortestColumnIndex] += placeable.height + if (columnHeights[shortestColumnIndex] == 0) 0 else spacerHeight // 第一行不需要垂直间隙

            // 缓存该item放置位置，在place中使用
            itemXPosition[index] =
                shortestColumnIndex * (itemWidth + spacerWidth) + if (shortestColumnIndex == columnCount - 1) spacerRemainder else 0
            itemYPosition[index] = columnHeights[shortestColumnIndex] - placeable.height
        }

        layout(constraints.maxWidth, columnHeights.max()) {
            placeables.forEachIndexed { index, placeable ->
                placeable.place(itemXPosition[index], itemYPosition[index])
            }
        }
    }
}


@Composable
fun MyStaggeredGridLayoutTest(modifier: Modifier) {

    val list = rememberSaveable("MyStaggeredGridLayoutTest") { FakeData.fakeRandomStringList(30) }

    MyStaggeredGridLayout(modifier, 3) {
        list.forEach { str ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(str, fontWeight = FontWeight.Bold)
            }
        }
    }

}
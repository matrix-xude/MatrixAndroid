package com.xxd.compose.ui.scroll.nested

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 一个简单的嵌套滑动
 */


@Composable
fun MySimpleNestScroll() {

    val maxHeaderHeight = 180.dp
    val maxHeaderPx = with(LocalDensity.current) { maxHeaderHeight.roundToPx().toFloat() }
    // header偏移量y，[-maxHeaderPx, 0]
    var headerOffset by remember { mutableFloatStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val y = available.y
                if (y < 0) { // 上滑
                    if (headerOffset + y > -maxHeaderPx) { // 当前消耗完全部上移，还大于0，让其消耗全部y轴偏移量
                        headerOffset += y
                        return Offset(x = 0f, y = y) // 返回值是消耗的偏移量
                    } else {
                        return Offset(x = 0f, y = -maxHeaderPx - headerOffset).apply { headerOffset = -maxHeaderPx }
                    }
                }


                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val y = available.y
                if (y > 0) {  // 下滑
                    if (headerOffset + y < 0) {
                        headerOffset += y
                        return Offset(x = 0f, y = y)
                    } else {
                        return Offset(x = 0f, y = 0f - headerOffset).apply { headerOffset = 0f }
                    }
                }

                return Offset.Zero
            }
        }
    }


    Box(
        Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection) // 挂载到父级容器上
    ) {
        val density = LocalDensity.current
        // 滚动列表（作为 Child）
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (maxHeaderPx + headerOffset).roundToInt()) }
        ) {
            items(100) {
                Text(
                    "Item $it", modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }

        // Header 布局
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeaderHeight)
                .offset { IntOffset(0, headerOffset.roundToInt()) }
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text("Collapsing Header", modifier = Modifier.align(Alignment.Center))
        }
    }
}
package com.xxd.compose.ui.component.collapsing

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.R

/**
 *    author : xxd
 *    date   : 2026/10/8
 *    desc   : 使用自定义的 NestScroll
 */

@Composable
fun NestedScrollDemoScreen() {
    // 观察外部折叠进度，用于视差与渐隐
    var currentProgress by remember { mutableFloatStateOf(0f) }
    var headerOffSetPx by remember { mutableFloatStateOf(0f) }

    CollapsingHeaderLayout(
        modifier = Modifier.fillMaxSize(),
        onProgressChange = { offsetPx, progress ->
            headerOffSetPx = offsetPx
            currentProgress = progress
        },
        header = {
            // 外部自行设计的沉浸式大图头部
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clipToBounds()
                    .collapsingHeaderBehavior() // 👈 按需决定是否支持手势协同
            ) {
                // 背景大图：带轻微视差动画
                Image(
                    painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // 进度越大，图片下移做相反视差，同时微缩放
                            translationY = currentProgress * 100f
                            scaleX = 1f + (currentProgress * 0.05f)
                            scaleY = 1f + (currentProgress * 0.05f)
                        }
                )

                // 大标题：折叠到一半时开始快速淡出
                Text(
                    text = "Exploring Parks",
                    color = Color.White,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, bottom = 24.dp)
                        .graphicsLayer {
                            alpha = (1f - currentProgress * 1.5f).coerceAtLeast(0f)
                        }
                )
            }

            // 常驻小导航栏：折叠快结束时渐现
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(48.dp)
                    .pin() // 👈 容器自动扫描此处，将其测量高度作为 minHeaderHeight
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "Exploring Parks",
                    color = Color.White,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .graphicsLayer {
                            // 折叠度 > 0.8 时才开始浮现出来
                            alpha = ((currentProgress - 0.8f) * 5f).coerceIn(0f, 1f)
                        }
                )
            }

        },
        content = {
            // 列表内部无需打任何 offset 修饰符，高度已由 Layout 自动锁定
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(60) { index ->
                    Text(
                        text = "Detail Item #$index",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                    HorizontalDivider(color = Color.LightGray)
                }
            }
        }
    )
}

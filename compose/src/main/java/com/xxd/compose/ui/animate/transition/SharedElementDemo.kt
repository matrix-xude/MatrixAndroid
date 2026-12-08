package com.xxd.compose.ui.animate.transition

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 A + LookaheadScope（跨层级共享元素过渡）：
 *             SharedTransitionLayout + Modifier.sharedElement + Modifier.sharedBounds
 *             底层依托 LookaheadScope 前瞻测量目标 Rect，由 BoundsAnimation（Transition.DeferredAnimation）
 *             插值并提升绘制到顶层 Overlay GraphicsLayer，避免被原父容器裁剪。
 */

private data class SharedCardItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val detail: String,
    val accentColor: Color
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedElementDemo() {
    val items = remember {
        listOf(
            SharedCardItem(
                id = 1,
                title = "Lookahead 前瞻测量",
                subtitle = "提前计算目标页 Rect",
                detail = "SharedTransitionLayout 内部创建 LookaheadScope，在正式布局前即可测出共享元素在目标状态中的最终坐标与宽高。",
                accentColor = Color(0xFF42A5F5)
            ),
            SharedCardItem(
                id = 2,
                title = "BoundsAnimation 插值",
                subtitle = "基于 Transition.DeferredAnimation",
                detail = "每个共享元素的边界变换由 BoundsAnimation 管理，挂载到 AnimatedVisibilityScope 的 Transition 主时钟上同步插值。",
                accentColor = Color(0xFF66BB6A)
            ),
            SharedCardItem(
                id = 3,
                title = "Overlay 顶层绘制",
                subtitle = "突破原父容器裁剪边界",
                detail = "过渡期间共享元素会被提升绘制到 SharedTransitionLayout 的顶层 Overlay GraphicsLayer，跨容器飞跃不会被卡片圆角或边界截断。",
                accentColor = Color(0xFFFF7043)
            )
        )
    }

    var selectedItem by remember { mutableStateOf<SharedCardItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "点击任意卡片进入详情态：圆形徽章使用 sharedElement 无缝飞跃，卡片背景与标题使用 sharedBounds 形变过渡。",
            style = MaterialTheme.typography.bodyMedium
        )

        // 关键 API：SharedTransitionLayout 提供 SharedTransitionScope 与 LookaheadScope
        SharedTransitionLayout(
            modifier = Modifier.weight(1f)
        ) {
            AnimatedContent(
                targetState = selectedItem,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "sharedElementContent"
            ) { target ->
                if (target == null) {
                    // 列表态
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // sharedBounds：适合容器背景、卡片等在起止状态内容结构不同的边界形变
                                    .sharedBounds(
                                        sharedContentState = rememberSharedContentState(key = "card-${item.id}"),
                                        animatedVisibilityScope = this@AnimatedContent,
                                        boundsTransform = { _, _ ->
                                            spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        }
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedItem = item },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // sharedElement：适合头像、图标等起止状态视觉一致的元素无缝飞跃
                                    Box(
                                        modifier = Modifier
                                            .sharedElement(
                                                sharedContentState = rememberSharedContentState(key = "badge-${item.id}"),
                                                animatedVisibilityScope = this@AnimatedContent
                                            )
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(item.accentColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "#${item.id}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.sharedBounds(
                                                sharedContentState = rememberSharedContentState(key = "title-${item.id}"),
                                                animatedVisibilityScope = this@AnimatedContent
                                            )
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // 详情态
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sharedBounds(
                                sharedContentState = rememberSharedContentState(key = "card-${target.id}"),
                                animatedVisibilityScope = this@AnimatedContent,
                                boundsTransform = { _, _ ->
                                    spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                }
                            ),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .sharedElement(
                                        sharedContentState = rememberSharedContentState(key = "badge-${target.id}"),
                                        animatedVisibilityScope = this@AnimatedContent
                                    )
                                    .size(104.dp)
                                    .clip(CircleShape)
                                    .background(target.accentColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${target.id}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = target.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.sharedBounds(
                                    sharedContentState = rememberSharedContentState(key = "title-${target.id}"),
                                    animatedVisibilityScope = this@AnimatedContent
                                )
                            )

                            Text(
                                text = target.detail,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(onClick = { selectedItem = null }) {
                                Text("返回列表")
                            }
                        }
                    }
                }
            }
        }
    }
}

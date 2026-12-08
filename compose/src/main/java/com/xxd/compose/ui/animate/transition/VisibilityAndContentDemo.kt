package com.xxd.compose.ui.animate.transition

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/12/01
 *    desc   : L3 管线 A（布局与内容级过渡）：
 *             1. AnimatedVisibility：Enter/ExitTransition '+' 合并、子项 animateEnterExit、MutableTransitionState 保活观测
 *             2. AnimatedContent & Crossfade：SnapshotStateList 双节点共存 + SizeTransform 容器尺寸过渡 + Crossfade 轻量对比
 */

@Composable
fun AnimatedVisibilityDemo() {
    // 使用 MutableTransitionState 既可实现“首帧自动入场”，又能实时观测 currentState / targetState 的退场保活周期
    val visibleState = remember {
        MutableTransitionState(initialState = false).apply {
            targetState = true
        }
    }

    val lifecycleDesc = when {
        visibleState.isIdle && visibleState.currentState -> "已完全可见 (Idle, Visible)"
        !visibleState.isIdle && visibleState.targetState -> "正在入场 (PreEnter -> Visible)"
        !visibleState.isIdle && !visibleState.targetState -> "正在退场保活中 (Visible -> PostExit，SlotTable 暂未卸载)"
        else -> "已彻底卸载 (Idle, PostExit)"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "AnimatedVisibility 将 Boolean 映射为三态 EnterExitState，退场期间保活在 SlotTable，待最慢子动画结束后才卸载。",
            style = MaterialTheme.typography.bodyMedium
        )

        Button(onClick = { visibleState.targetState = !visibleState.targetState }) {
            Text(if (visibleState.targetState) "触发退场 (隐藏)" else "触发入场 (显示)")
        }

        Text(
            text = "状态观测：$lifecycleDesc",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // 1. 外层通过 + 运算符合并 TransitionData，收口到单个 EnterExitTransitionModifierNode
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(tween(400)) + expandVertically(tween(400)),
            exit = fadeOut(tween(500)) + shrinkVertically(tween(500))
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "父容器：fade + expand/shrinkVertically",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    // 2. 子项通过 AnimatedVisibilityScope.animateEnterExit 叠加独立进出场动画（更慢的 800ms 会拉长整体保活时间）
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .animateEnterExit(
                                    enter = slideInHorizontally(tween(600)) { -it } + scaleIn(tween(600)),
                                    exit = slideOutHorizontally(tween(800)) { -it } + scaleOut(tween(800))
                                )
                                .size(88.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF42A5F5)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("左滑+缩放\n800ms", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }

                        Box(
                            modifier = Modifier
                                .animateEnterExit(
                                    enter = slideInVertically(tween(700)) { it / 2 } + fadeIn(tween(700)),
                                    exit = slideOutVertically(tween(700)) { it / 2 } + fadeOut(tween(700))
                                )
                                .size(88.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF66BB6A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("下移+淡入\n700ms", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedContentAndCrossfadeDemo() {
    var count by remember { mutableIntStateOf(0) }
    var cardExpanded by remember { mutableStateOf(false) }
    var crossfadeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. AnimatedContent：方向感知数字滚动（ContentTransform）
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. AnimatedContent：方向感知数字滚动 (togetherWith + SizeTransform)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(onClick = { count-- }) { Text("- 1") }

                    // 根据 targetState 与 initialState 大小关系动态决定向上或向下滚入
                    AnimatedContent(
                        targetState = count,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInVertically { height -> height } + fadeIn())
                                    .togetherWith(slideOutVertically { height -> -height } + fadeOut())
                            } else {
                                (slideInVertically { height -> -height } + fadeIn())
                                    .togetherWith(slideOutVertically { height -> height } + fadeOut())
                            }.using(SizeTransform(clip = false))
                        },
                        label = "counterContent"
                    ) { targetCount ->
                        Text(
                            text = "$targetCount",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(onClick = { count++ }) { Text("+ 1") }
                }
            }
        }

        // 2. AnimatedContent + SizeTransform：内容切换时平滑过渡容器尺寸
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "2. AnimatedContent + SizeTransform（新旧节点双存 + 测量期尺寸平滑过渡）",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Button(onClick = { cardExpanded = !cardExpanded }) {
                    Text(if (cardExpanded) "切回简要内容" else "切换为详细内容")
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF3949AB))
                ) {
                    AnimatedContent(
                        targetState = cardExpanded,
                        transitionSpec = {
                            fadeIn(tween(220, delayMillis = 80))
                                .togetherWith(fadeOut(tween(150)))
                                .using(
                                    SizeTransform { initialSize, targetSize ->
                                        if (targetState) {
                                            // 展开时平滑 350ms 过渡
                                            tween<IntSize>(durationMillis = 350)
                                        } else {
                                            tween<IntSize>(durationMillis = 280)
                                        }
                                    }
                                )
                        },
                        label = "sizeTransformCard"
                    ) { expanded ->
                        if (!expanded) {
                            Text(
                                text = "简要标签",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("详细内容面板", color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "AnimatedContent 内部通过 SnapshotStateList<S> 暂存新旧两个节点，key(state) 防错位，外层 Transition 配合 SizeTransform 平滑过渡容器边界。",
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Crossfade：仅做淡入淡出的轻量特化版
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "3. Crossfade（仅做 alpha 淡入淡出的轻量特化封装）",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("页面 A", "页面 B", "页面 C").forEachIndexed { idx, label ->
                        OutlinedButton(onClick = { crossfadeTab = idx }) {
                            Text(label)
                        }
                    }
                }
                Crossfade(
                    targetState = crossfadeTab,
                    animationSpec = tween(durationMillis = 450),
                    label = "crossfadeDemo"
                ) { tab ->
                    val (bg, title) = when (tab) {
                        0 -> Color(0xFF00897B) to "Crossfade 页面 A"
                        1 -> Color(0xFFFB8C00) to "Crossfade 页面 B"
                        else -> Color(0xFF8E24AA) to "Crossfade 页面 C"
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

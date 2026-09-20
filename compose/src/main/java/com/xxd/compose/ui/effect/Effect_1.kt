package com.xxd.compose.ui.effect

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.xxd.compose.R
import com.xxd.compose.util.ColorUtil
import kotlin.coroutines.EmptyCoroutineContext

private fun printTag(str: String) {
    Log.d("xxd-effect", str)
}

/**
 * 研究各种附带效应 Effect
 */
@Composable
fun Effect1() {

    val produceState = produceState(initialValue = 1) {
        awaitDispose {
            value = 2
            Log.d("xxd-effect", "trace awaitDispose : $value")
        }
    }

    var key by remember {
        mutableIntStateOf(0)
    }

    Column(
        modifier = Modifier
            .width(200.dp)
            .height(300.dp)
            .background(color = Color(0xFF00FF00))
    ) {

        Text(
            modifier = Modifier
                .size(100.dp, 150.dp)
                .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(20))
                .padding(10.dp)
                .clickable { key++ }
                .apply { printTag("trace Text-Modifier Effect之前") }, // 检测 LaunchedEffect
            text = "我在Effect之前",
            overflow = TextOverflow.Ellipsis,
            color = colorResource(id = R.color.compose_purple_700),
        ).apply { printTag("trace Text Effect之前") }

        // 这些代码放在Text之前执行的也执行的比Text晚，可能是Effect中开启了协程的原因
        LaunchedEffect(key1 = key) {
            Log.d("xxd-effect", "trace LaunchedEffect : key1=$key")
        }

        DisposableEffect(key1 = key) {
            Log.d("xxd-effect", "trace DisposableEffect : key1=$key")

            onDispose {
                Log.d("xxd-effect", "trace DisposableEffect onDispose : key1=$key")
            }
        }

        SideEffect {
            Log.d("xxd-effect", "trace SideEffect : key1=$key")
        }

        /** rememberCoroutineScope() 并没有什么高深莫测的魔法，它做的事情剥离出来就是这三点：
        1. 单纯缓存一个 Scope：在 Slot Table 里 remember 了一个 CoroutineScope，重组时不重复创建。
        2. 连接协程树：它的 Job 是挂在 Compose 树父级 Job（applyCoroutineContext[Job]）下的子节点，整棵 UI 树如果销毁，它会被连带取消；同时继承调度器和硬件时钟。
        3.绑定槽位生命周期：用 RememberObserver 包了一层，节点离开屏幕触发 onForgotten() 时，自动调用一次 scope.cancel() 兜底。
         */
        val rememberCoroutineScope = rememberCoroutineScope {
            Log.d("xxd-effect", "trace rememberCoroutineScope")
            EmptyCoroutineContext
        }

        Text(
            modifier = Modifier
                .size(100.dp, 150.dp)
                .background(color = ColorUtil.randomColor(), shape = RoundedCornerShape(20))
                .padding(10.dp)
                .clickable { key++ }
                .apply { Log.d("xxd-effect", "trace Text-Modifier Effect之后") }, // 检测 LaunchedEffect
            text = "我在Effect之后",
            overflow = TextOverflow.Ellipsis,
            color = colorResource(id = R.color.compose_purple_700),
        ).apply { printTag("trace Text Effect之后") }
    }
}
















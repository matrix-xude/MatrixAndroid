package com.xxd.compose.ui.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 *    author : xxd
 *    date   : 2026/9/21
 *    desc   : 
 */

@Composable
fun ComposeLayout1() {
    var offSetX by remember { mutableStateOf(0.dp) }

    Box(modifier = Modifier.offset(x = offSetX, y = 0.dp))
    Box(modifier = Modifier.offset { IntOffset(offSetX.roundToPx(), 0) })
}
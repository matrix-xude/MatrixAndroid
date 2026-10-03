package com.xxd.compose.ui.draw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.setFrom
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.scaleMatrix
import androidx.core.graphics.translationMatrix
import kotlin.contracts.contract

/**
 *    author : xxd
 *    date   : 2026/10/3
 *    desc   : 自定义一个扇形渐变的 View
 */

@Composable
fun MyCustomView(modifier: Modifier = Modifier, degree: Float = 135f) {

    // Canvas 就是 Spacer + drawBehind
    Canvas(
        modifier = modifier
            .background(color = Color.White)
            .layout(measure = { measurable, constraints ->
                // 按照 500 * 500 的比例去测量
                val targetWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else 500
                val targetHeight = targetWidth

                val placeable = measurable.measure(
                    constraints.copy(
                        minWidth = targetWidth,
                        maxWidth = targetWidth,
                        minHeight = targetHeight,
                        maxHeight = targetHeight
                    )
                )

                layout(targetWidth, targetHeight) {
                    placeable.place(0, 0)
                }
            })
    ) {


        // 就按照 500 * 500 的比例去绘制
        val scaleFactor = size.width / 500f

        // 以左上角 (0, 0) 为缩放原点（默认是中心 center）
        // 所有变换都是正向矩阵操作，就是从当前坐标系变换到目标坐标系（一般是到父坐标系），缩放也是正向的，就是当前内部的坐标 * scaleFactor
        scale(scaleFactor, scaleFactor, Offset.Zero) {
            drawLine(color = Color.Black, start = Offset(250f, 50f), end = Offset(250f, 450f), strokeWidth = 3f)
            drawLine(color = Color.Black, start = Offset(50f, 250f), end = Offset(450f, 250f), strokeWidth = 3f)


            val brush =
                Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFFFF1744),
                        Color(0xFFFFEA00),
                        Color(0xFF00E676),
                        Color(0xFF2979FF),
                        Color(0xFFFF1744)
                    ), center = Offset(250f, 250f)
                )

            // 通过 外接矩形（即 topLeft 和 size）以及 描边样式（DrawStyle）来间接决定的。
            val topLeft = Offset(50f, 50f)
            val size = Size(400f, 400f)

            // Brush.sweepGradient 固定从 3 点钟方向（0° / 正 X 轴）开始，沿顺时针方向渐变
            rotate(degrees = -90f, pivot = Offset(250f, 250f)) {
                drawArc(
                    brush = brush,
                    startAngle = 0f,
                    sweepAngle = degree,
                    useCenter = true,
                    topLeft = topLeft,
                    size = size
                )
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun MyCustomViewPreview() {
    Column(
        modifier = Modifier
            .width(300.dp)
            .height(600.dp)
            .padding(15.dp)
    ) {
        Text(text = "自定义View", color = Color.Red)
        Spacer(modifier = Modifier.height(20.dp))
        MyCustomView(degree = 178f, modifier = Modifier.fillMaxWidth())
    }
}
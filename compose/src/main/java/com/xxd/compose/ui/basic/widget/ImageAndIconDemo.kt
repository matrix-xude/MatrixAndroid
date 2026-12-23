package com.xxd.compose.ui.basic.widget

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.xxd.compose.R
import com.xxd.compose.ui.basic.DemoOptionSelector
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Image 图片缩放模式（ContentScale）、裁剪、滤镜与 Icon 图标演示
 */

private enum class ContentScaleOption(val label: String, val scale: ContentScale) {
    Fit("Fit", ContentScale.Fit),
    Crop("Crop", ContentScale.Crop),
    FillBounds("FillBounds", ContentScale.FillBounds),
    FillWidth("FillWidth", ContentScale.FillWidth),
    FillHeight("FillHeight", ContentScale.FillHeight),
    Inside("Inside", ContentScale.Inside),
    None("None", ContentScale.None),
}

@Composable
fun ImageAndIconDemoScreen() {
    var scaleOption by remember { mutableStateOf(ContentScaleOption.Crop) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Image ContentScale 缩放模式实时切换
        DemoSectionCard(
            title = "1. Image.contentScale（缩放与裁剪模式）",
            description = "固定宽高的矩形容器，切换 ContentScale 观察图片如何适配边界。",
        ) {
            DemoOptionSelector(
                label = "选择 ContentScale",
                options = ContentScaleOption.entries.map { it.label to it },
                selected = scaleOption,
                onSelected = { scaleOption = it },
            )

            Image(
                painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                contentDescription = "示例图片",
                contentScale = scaleOption.scale,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            )
        }

        // 2. 裁剪（圆形头像/圆角）与 ColorFilter（灰度/着色）
        DemoSectionCard(
            title = "2. clip 裁剪、alpha 透明度与 ColorFilter 滤镜",
            description = "结合 Modifier.clip(CircleShape) 制作头像，利用 ColorFilter.colorMatrix 可实现置灰等效果。",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                        contentDescription = "圆形头像",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    )
                    Text("CircleShape", style = MaterialTheme.typography.labelSmall)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // 通过 ColorMatrix 将饱和度设为 0 实现灰度滤镜
                    val grayMatrix = remember { ColorMatrix().apply { setToSaturation(0f) } }
                    Image(
                        painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                        contentDescription = "灰度滤镜",
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.colorMatrix(grayMatrix),
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Text("灰度滤镜", style = MaterialTheme.typography.labelSmall)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.compose_bg_xiaozi),
                        contentDescription = "半透明",
                        contentScale = ContentScale.Crop,
                        alpha = 0.45f,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Text("alpha=0.45", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // 3. Icon 矢量图标与着色
        DemoSectionCard(
            title = "3. Icon（ImageVector 与 drawable 资源）",
            description = "Icon 默认会对单色图标应用 tint（LocalContentColor）；展示多色原图图标时需传 tint = Color.Unspecified。",
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Star",
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(32.dp),
                )
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp),
                )
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Account",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(32.dp),
                )
                // 使用本地 drawable 资源，tint = Color.Unspecified 保留图标原始色彩
                Icon(
                    painter = painterResource(id = R.drawable.compose_telegram),
                    contentDescription = "Telegram",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

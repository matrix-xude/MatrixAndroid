package com.xxd.compose.ui.basic.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xxd.compose.ui.basic.DemoOptionSelector
import com.xxd.compose.ui.basic.DemoSectionCard

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Text 文本组件基础样式、溢出裁剪、富文本 AnnotatedString 与可选复制演示
 */

@Composable
fun TextDemoScreen() {
    var overflow by remember { mutableStateOf(TextOverflow.Ellipsis) }
    var maxLines by remember { mutableIntStateOf(2) }
    var textAlign by remember { mutableStateOf(TextAlign.Start) }
    var clickedLinkHint by remember { mutableStateOf("点击下方高亮链接试试") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. 常用文字样式属性
        DemoSectionCard(
            title = "1. 基础字体样式（fontSize / fontWeight / fontStyle / decoration）",
            description = "优先使用 MaterialTheme.typography，也可按需单独覆盖字号、字重、字间距与装饰线。",
        ) {
            Text(
                text = "Bold + 20.sp + Primary Color",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Italic + Monospace + letterSpacing(2.sp)",
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp,
            )
            Text(
                text = "下划线 TextDecoration.Underline",
                textDecoration = TextDecoration.Underline,
            )
            Text(
                text = "删除线 TextDecoration.LineThrough",
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // 2. 多行溢出与对齐方式
        DemoSectionCard(
            title = "2. maxLines、TextOverflow 与 textAlign",
            description = "控制长文本的最大行数、超出时的截断策略以及段落对齐方式。",
        ) {
            DemoOptionSelector(
                label = "TextOverflow",
                options = listOf(
                    "Ellipsis" to TextOverflow.Ellipsis,
                    "Clip" to TextOverflow.Clip,
                    "Visible" to TextOverflow.Visible,
                ),
                selected = overflow,
                onSelected = { overflow = it },
            )
            DemoOptionSelector(
                label = "maxLines",
                options = listOf("1 行" to 1, "2 行" to 2, "4 行" to 4),
                selected = maxLines,
                onSelected = { maxLines = it },
            )
            DemoOptionSelector(
                label = "textAlign",
                options = listOf(
                    "Start" to TextAlign.Start,
                    "Center" to TextAlign.Center,
                    "End" to TextAlign.End,
                ),
                selected = textAlign,
                onSelected = { textAlign = it },
            )

            Text(
                text = "Jetpack Compose 是 Android 推荐的现代声明式 UI 工具包。通过更少的代码、强大的工具和直观的 Kotlin API，可以更快速地构建精美的原生界面。",
                maxLines = maxLines,
                overflow = overflow,
                textAlign = textAlign,
                lineHeight = 22.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp),
            )
        }

        // 3. AnnotatedString 富文本与可点击链接（LinkAnnotation）
        DemoSectionCard(
            title = "3. AnnotatedString 富文本与 LinkAnnotation",
            description = "使用 buildAnnotatedString 在同一段文本中组合多种 SpanStyle，并通过 LinkAnnotation.Clickable 响应局部点击。",
        ) {
            val richText = buildAnnotatedString {
                append("登录即表示同意 ")
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "protocol",
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ),
                    ) {
                        clickedLinkHint = "点击了：《用户协议》"
                    },
                ) {
                    append("《用户协议》")
                }
                append(" 与 ")
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "privacy",
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ),
                    ) {
                        clickedLinkHint = "点击了：《隐私政策》"
                    },
                ) {
                    append("《隐私政策》")
                }
                append("，并支持 ")
                // SpanStyle 支持 Brush 渐变文字
                withStyle(
                    SpanStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF42A5F5), Color(0xFFAB47BC), Color(0xFFEF5350)),
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                    ),
                ) {
                    append("渐变高亮文案")
                }
            }

            Text(text = richText, lineHeight = 24.sp)
            Text(
                text = clickedLinkHint,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }

        // 4. SelectionContainer 长按可选中复制
        DemoSectionCard(
            title = "4. SelectionContainer（长按可选中复制）",
            description = "Compose 中的 Text 默认不可选中，包裹在 SelectionContainer 中即可支持长按选中和复制。",
        ) {
            SelectionContainer {
                Text(
                    text = "长按这段文字可以拖动手柄选中并复制：Compose-Basic-Text-Demo-2026",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

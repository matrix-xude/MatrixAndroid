package com.xxd.compose.ui.beginner

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/11/19
 *    desc   : Beginner 基础组件页面路由
 */

@Serializable
data object BeginnerNavRoute : NavRoute

val BeginnerNav = FeatureNavGraph {
    composable<BeginnerNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Beginner",
            pages = listOf(
                // BasicLayout.kt
                NavTabPage("RowTest") { RowTest() },
                NavTabPage("ColumnTest") { ColumnTest() },
                NavTabPage("BoxTest") { BoxTest() },
                NavTabPage("BoxWithConstraints") { UseBoxWithConstraintsTest() },
                NavTabPage("LocalCustomColors") { LocalCustomColorsTest() },
                // BasicModifier.kt
                NavTabPage("ModifierSimple") { TestModifierSimple() },
                NavTabPage("ModifierSimple2") { TestModifierSimple2() },
                NavTabPage("ModifierSimple3") { TestModifierSimple3() },
                // BasicView.kt
                NavTabPage("TextTest") { TextTest() },
                NavTabPage("ImageTest") { ImageTest() },
                NavTabPage("IconTest") { IconTest() },
                NavTabPage("ButtonTest") { ButtonTest() },
                // ComposeByteCode.kt
                NavTabPage("ComposeByteCode") { ComposeByteCodeTest() },
                // ConstraintLayout.kt
                NavTabPage("ConstraintLayout") { TestUseConstraintLayout() },
                NavTabPage("ConstraintLayout2") { TestUseConstraintLayout2() },
                // CustomLayout.kt
                NavTabPage("MyCustomLayout") { TestMyCustomLayout() },
                // CustomModifier.kt
                NavTabPage("CustomFirstBaseline") { CustomFirstBaseline() },
                NavTabPage("TwoTextTest") { TwoTextTest() },
            )
        )
    }
}

val BeginnerGraphs: List<FeatureNavGraph> = listOf(BeginnerNav)

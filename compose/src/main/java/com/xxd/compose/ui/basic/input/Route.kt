package com.xxd.compose.ui.basic.input

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 输入与选择组件（TextField / Selection / Slider / Chip）路由定义
 */

@Serializable
data object BasicInputNavRoute : NavRoute

@Serializable
data object BasicTextFieldDemoRoute : NavRoute

@Serializable
data object BasicSelectionDemoRoute : NavRoute

@Serializable
data object BasicSliderDemoRoute : NavRoute

@Serializable
data object BasicChipSegmentedDemoRoute : NavRoute

val BasicInputNav = FeatureNavGraph {
    composable<BasicInputNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Basic Input",
            pages = listOf(
                NavTabPage("TextField") { TextFieldDemoScreen() },
                NavTabPage("Selection") { SelectionDemoScreen() },
                NavTabPage("Slider") { SliderDemoScreen() },
                NavTabPage("Chip & Segmented") { ChipAndSegmentedDemoScreen() },
            ),
        )
    }
    composable<BasicTextFieldDemoRoute> { _ -> TextFieldDemoScreen() }
    composable<BasicSelectionDemoRoute> { _ -> SelectionDemoScreen() }
    composable<BasicSliderDemoRoute> { _ -> SliderDemoScreen() }
    composable<BasicChipSegmentedDemoRoute> { _ -> ChipAndSegmentedDemoScreen() }
}

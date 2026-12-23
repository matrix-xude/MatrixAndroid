package com.xxd.compose.ui.basic.feedback

import androidx.navigation.compose.composable
import com.xxd.compose.structure.FeatureNavGraph
import com.xxd.compose.structure.NavRoute
import com.xxd.compose.structure.NavTabContainerScreen
import com.xxd.compose.structure.NavTabPage
import kotlinx.serialization.Serializable

/**
 *    author : xxd
 *    date   : 2026/12/15
 *    desc   : Material3 反馈、进度与弹窗组件路由定义
 */

@Serializable
data object BasicFeedbackNavRoute : NavRoute

@Serializable
data object BasicProgressBadgeDemoRoute : NavRoute

@Serializable
data object BasicDialogMenuDemoRoute : NavRoute

@Serializable
data object BasicSheetSnackbarDemoRoute : NavRoute

val BasicFeedbackNav = FeatureNavGraph {
    composable<BasicFeedbackNavRoute> { _ ->
        NavTabContainerScreen(
            title = "Basic Feedback",
            pages = listOf(
                NavTabPage("Progress & Badge") { ProgressAndBadgeDemoScreen() },
                NavTabPage("Dialog & Menu") { DialogAndMenuDemoScreen() },
                NavTabPage("Sheet & Snackbar") { SheetAndSnackbarDemoScreen() },
            ),
        )
    }
    composable<BasicProgressBadgeDemoRoute> { _ -> ProgressAndBadgeDemoScreen() }
    composable<BasicDialogMenuDemoRoute> { _ -> DialogAndMenuDemoScreen() }
    composable<BasicSheetSnackbarDemoRoute> { _ -> SheetAndSnackbarDemoScreen() }
}

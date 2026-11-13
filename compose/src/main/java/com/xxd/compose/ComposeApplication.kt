package com.xxd.compose

import com.xxd.common.base.BaseApplication
import dagger.hilt.android.HiltAndroidApp

/**
 * 当组件化单独运行 :compose 模块 (isModularize = true) 时使用的 Hilt 入口 Application
 */
@HiltAndroidApp
class ComposeApplication : BaseApplication()

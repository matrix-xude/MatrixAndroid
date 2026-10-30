package com.xxd.view

import com.therouter.inject.ServiceProvider
import com.xxd.common.provider.IViewProvide
import com.xxd.common.util.log.LogUtil

/**
 *    author : xxd
 *    date   : 2022/6/28
 *    desc   :
 */
@ServiceProvider(returnType = IViewProvide::class)
class ViewProvideImpl : IViewProvide {

    override fun show(string: String) {
        LogUtil.d("com.xxd.view.ViewProvideImpl fun() show $string")
    }
}
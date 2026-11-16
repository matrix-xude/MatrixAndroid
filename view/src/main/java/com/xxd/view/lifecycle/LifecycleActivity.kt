package com.xxd.view.lifecycle

import android.os.Bundle
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.xxd.common.base.activity.BaseTitleActivity
import com.xxd.view.R
import com.xxd.view.databinding.ViewActivityLifecycleBinding

/**
 *    author : xxd
 *    date   : 2026/11/17
 *    desc   : 切换原理差别及生命周期变化
 *    1. Replace 切换：会将被替换掉的 Fragment 移除，其 View 会被销毁，走到 ON_DESTROY，
 *      当重新 replace 回来时，View 也会重新创建 (ON_CREATE -> ON_START -> ON_RESUME)。
 *      如果该 Fragment 不在回退栈中，其自身也会销毁。
 *    2. Show/Hide 切换：仅仅是改变 View 的可见性，它不会引起 Fragment 及其 View 的生命周期变化。你只会首次 add() 时看到创建周期，
 *      之后再次 hide 或 show 时，你会在日志中发现并没有任何 Lifecycle 的 Event 回调触发。
 *     （注：如果需要在 show/hide 模式下监听页面可见性，通常需借助 onHiddenChanged(hidden: Boolean) 或使用新版 Navigation 等方案）。
 */
class LifecycleActivity : BaseTitleActivity() {

    private lateinit var binding: ViewActivityLifecycleBinding

    private var replaceFragment1: Fragment? = null
    private var replaceFragment2: Fragment? = null

    private var showHideFragment1: Fragment? = null
    private var showHideFragment2: Fragment? = null

    override fun provideBaseTitleRootView(rootView: ViewGroup) {
        binding = ViewActivityLifecycleBinding.inflate(layoutInflater, rootView, true)
    }

    override fun getTitleName(): CharSequence? {
        return "Fragment生命周期研究"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始加载Replace的Fragment 1
        replaceFragment1 = LifecycleFragment.newInstance("Replace", 1)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fl_replace, replaceFragment1!!)
            .commit()

        // 初始加载Show/Hide的Fragment 1
        showHideFragment1 = LifecycleFragment.newInstance("ShowHide", 1)
        supportFragmentManager.beginTransaction()
            .add(R.id.fl_show_hide, showHideFragment1!!)
            .commit()

        binding.btnReplace1.setOnClickListener {
            if (replaceFragment1 == null) {
                replaceFragment1 = LifecycleFragment.newInstance("Replace", 1)
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fl_replace, replaceFragment1!!)
                .commit()
        }

        binding.btnReplace2.setOnClickListener {
            if (replaceFragment2 == null) {
                replaceFragment2 = LifecycleFragment.newInstance("Replace", 2)
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fl_replace, replaceFragment2!!)
                .commit()
        }

        binding.btnShow1.setOnClickListener {
            if (showHideFragment1 == null) {
                showHideFragment1 = LifecycleFragment.newInstance("ShowHide", 1)
                supportFragmentManager.beginTransaction().add(R.id.fl_show_hide, showHideFragment1!!).commit()
            }
            val transaction = supportFragmentManager.beginTransaction()
            showHideFragment2?.let { transaction.hide(it) }
            transaction.show(showHideFragment1!!).commit()
        }

        binding.btnShow2.setOnClickListener {
            if (showHideFragment2 == null) {
                showHideFragment2 = LifecycleFragment.newInstance("ShowHide", 2)
                supportFragmentManager.beginTransaction().add(R.id.fl_show_hide, showHideFragment2!!).commit()
            }
            val transaction = supportFragmentManager.beginTransaction()
            showHideFragment1?.let { transaction.hide(it) }
            transaction.show(showHideFragment2!!).commit()
        }
    }
}
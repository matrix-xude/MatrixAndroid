package com.xxd.view.material.tablayout

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
import com.orhanobut.logger.Logger
import com.xxd.common.base.fragment.BaseFragment
import com.xxd.common.extend.binding
import com.xxd.view.databinding.ViewFragmentTopicBaseBinding

/**
 *    author : xxd
 *    date   : 2021/7/26
 *    desc   : 话题页面的数据都高度重合，抽取为BaseFragment
 */
class TopicBaseFragment(private val index: Int) : BaseFragment() {

    private var viewBinding by binding<ViewFragmentTopicBaseBinding>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewBinding = ViewFragmentTopicBaseBinding.inflate(layoutInflater, container, false)
        return viewBinding.root
    }

    override fun initView() {
        super.initView()
        /*查看Fragment的生命周期, 在ViewPager2的FragmentStateAdapter中使用
          只能查看到 ON_CREATE,ON_START,ON_RESUME,ON_PAUSE,剩余2个无法监听到，可能是ON_STOP之后直接销毁了Fragment，导致该lifecycle被回收了
          不在前台时处于ON_PAUSE
          原理为 (BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) 的概念，ViewPager2默认为transaction.setMaxLifecycle(currentFragment, Lifecycle.State.STARTED)
        */
        lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                Logger.t("lifecycle").d("Fragment$index 自身, Event $event")
            }
        })
        // 查看View的生命周期，在ViewPager2的FragmentStateAdapter中使用与Fragment的生命周期一致
        viewLifecycleOwner.lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                Logger.t("lifecycle").d("Fragment$index 的View, Event $event")
            }
        })
    }

    @SuppressLint("SetTextI18n")
    override fun initDataLazy() {
        super.initDataLazy()
        viewBinding.tv1.text = "Amber $index"
        Logger.d("Fragment$index, 执行 initDataLazy")
    }

    override fun initDataImmediately() {
        super.initDataImmediately()
        Logger.d("Fragment$index, 执行 initDataImmediately")
    }
}
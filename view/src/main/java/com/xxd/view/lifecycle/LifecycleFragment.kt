package com.xxd.view.lifecycle

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.orhanobut.logger.Logger
import com.xxd.common.base.fragment.BaseFragment
import com.xxd.view.databinding.ViewFragmentLifecycleBinding

class LifecycleFragment : BaseFragment() {

    private var _binding: ViewFragmentLifecycleBinding? = null
    private val binding get() = _binding!!
    
    private var index: Int = 0
    private var type: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ViewFragmentLifecycleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        index = arguments?.getInt(ARG_INDEX) ?: 0
        type = arguments?.getString(ARG_TYPE) ?: ""

        binding.tvText.text = "$type Fragment $index"

        viewLifecycleOwner.lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                Logger.t("lifecycle").d("$type Fragment $index 的View, Event $event")
            }
        })
        
        lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                Logger.t("lifecycle").d("$type Fragment $index 的自身, Event $event")
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_INDEX = "index"
        private const val ARG_TYPE = "type"

        fun newInstance(type: String, index: Int): LifecycleFragment {
            val fragment = LifecycleFragment()
            val args = Bundle()
            args.putInt(ARG_INDEX, index)
            args.putString(ARG_TYPE, type)
            fragment.arguments = args
            return fragment
        }
    }
}
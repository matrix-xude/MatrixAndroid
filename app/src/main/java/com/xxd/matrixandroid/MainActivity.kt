package com.xxd.matrixandroid

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.therouter.TheRouter
import com.xxd.matrixandroid.databinding.AppActivityMainBinding
import com.xxd.matrixandroid.di.HiltSampleService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sampleService: HiltSampleService

//    @Autowired
//    lateinit var viewProvider: IViewProvide

    private lateinit var viewBinding: AppActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewBinding = AppActivityMainBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)
        initListener()
        Log.d("HiltTest", sampleService.getInfo())
    }

    private fun initListener() {

        viewBinding.tvName.setOnClickListener {
//            startActivity(Intent(this,MainActivity::class.java))
            TheRouter
                .build("/view/activity/main")
                .withInt("position",1)
                .withString("key","just do it")
                .navigation()

//            val uri = Uri.Builder()
//                .scheme("")
//                .authority("mai")
//                .path("")
//                .appendQueryParameter("","")
//                .build()
//            TheRouter
//                .build(Uri.parse("http://main/thread/activity/main?position=1&key=aaa"))
//                .navigation()
//            viewProvider.show("高级")
        }

//        viewBinding.tv1.onClick {
//            TheRouter.inject(this)
//        }

    }
}
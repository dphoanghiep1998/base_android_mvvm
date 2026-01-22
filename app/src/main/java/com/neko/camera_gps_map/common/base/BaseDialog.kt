package com.neko.camera_gps_map.common.base

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.viewbinding.ViewBinding

abstract class BaseDialog<VB : ViewBinding>(
    context: Context,
    private val bindingInflater: (LayoutInflater) -> VB,
    val scale: Float = 0.95f,
    val canHide: Boolean = false,
    val canPan: Boolean = false,
    val isWrap: Boolean = true,
    val gravity: Int = Gravity.CENTER
) : Dialog(context) {
    private var _binding: VB? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setBackGroundDrawable()
        setCancelable(canHide)
        setCanceledOnTouchOutside(canHide)
        _binding = bindingInflater.invoke(layoutInflater)
        setContentView(binding.root)
        val width = (context.resources.displayMetrics.widthPixels * scale).toInt()
        val height =
            if (isWrap) ViewGroup.LayoutParams.WRAP_CONTENT else ViewGroup.LayoutParams.MATCH_PARENT
        window?.setLayout(width, height)
        window?.setGravity(gravity)
        if (canPan) {
//            window!!.decorView.systemUiVisibility =
//                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        } else {
//            window!!.decorView.systemUiVisibility =
//                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }
        initView()
    }


    abstract fun setBackGroundDrawable()
    abstract fun initView()

}
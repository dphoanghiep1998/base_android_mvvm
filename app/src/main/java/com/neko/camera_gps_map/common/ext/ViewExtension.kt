package com.neko.camera_gps_map.common.ext

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.SystemClock
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.neko.camera_gps_map.R
import com.neko.camera_gps_map.common.base.BaseActivity


fun View.visible() {
    this.visibility = View.VISIBLE
    this.isEnabled = true
}

fun View.invisible() {
    this.visibility = View.INVISIBLE
    this.isEnabled = false
}
fun View.clickSafe(debounceTime: Long = 200L, action: () -> Unit) {
    this.setOnClickListener(object : View.OnClickListener {
        private var lastClickTime: Long = 0

        override fun onClick(v: View) {
            if (SystemClock.elapsedRealtime() - lastClickTime < debounceTime) return
            else action()

            lastClickTime = SystemClock.elapsedRealtime()
        }
    })
}
fun View.clickCheckInternet(activity: BaseActivity<*>,action: (view:View) -> Unit){
    this.setOnClickListener(object : View.OnClickListener {
        private var lastClickTime: Long = 0

        override fun onClick(v: View) {
            if (SystemClock.elapsedRealtime() - lastClickTime < 200L) return
            else {
                if(isInternetAvailable(context)){
                    action(v)
                }else{
                    activity.toastDefault(R.string.internet_not_available)
                }
            }

            lastClickTime = SystemClock.elapsedRealtime()
        }
    })
}
fun View.gone() {
    this.visibility = View.GONE
    this.isEnabled = false
}

fun View.setVisibleOrGone(isVisible: Boolean) {
    visibility = if (isVisible) View.VISIBLE else View.GONE
}

fun View.setVisibleOrHide(isVisible: Boolean) {
    visibility = if (isVisible) View.VISIBLE else View.INVISIBLE
}

fun View.onGlobalLayout(callback: () -> Unit) {
    viewTreeObserver?.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
        override fun onGlobalLayout() {
            if (viewTreeObserver != null) {
                viewTreeObserver.removeOnGlobalLayoutListener(this)
                callback()
            }
        }
    })
}

fun SeekBar.onSeekChange(action: (Int) -> Unit) {
    this.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(
            seekBar: SeekBar?,
            progress: Int,
            fromUser: Boolean,
        ) {
            if (fromUser) {
                action(progress)
            }
        }

        override fun onStartTrackingTouch(seekBar: SeekBar?) {}

        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    })
}

@SuppressLint("ClickableViewAccessibility")
fun AppCompatEditText.canScroll() {
    this.setOnTouchListener(View.OnTouchListener { v, event ->
        if (this.hasFocus()) {
            v.parent.requestDisallowInterceptTouchEvent(true)
            when (event.action and MotionEvent.ACTION_MASK) {
                MotionEvent.ACTION_SCROLL -> {
                    v.parent.requestDisallowInterceptTouchEvent(false)
                    return@OnTouchListener true
                }
            }
        }
        false
    })
}

fun RecyclerView.setupLoadMore(
    positionInset: Int = 2, addCondition: (() -> Boolean) = { true }, onLoadMore: () -> Unit,
) {
    adapter ?: return
    addOnScrollListener(object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            (recyclerView.layoutManager as? LinearLayoutManager)?.let {
                if ((it.findLastVisibleItemPosition() > (adapter!!.itemCount) - positionInset) && addCondition()) {
                    onLoadMore.invoke()
                }
            }
        }
    })
}

fun TextView.textGradient(startColor: String, endColor: String) {
    post {
        val textWidth = paint.measureText(text.toString())
        val shader = LinearGradient(
            0f, 0f, textWidth, textSize,
            intArrayOf(startColor.toColorInt(), endColor.toColorInt()),
            null,
            Shader.TileMode.CLAMP
        )
        paint.shader = shader
        invalidate()
    }
}


fun AppCompatActivity.setStatusBarColor(color: Int) {
    window.statusBarColor = ContextCompat.getColor(this, color)
}
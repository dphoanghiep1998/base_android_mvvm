package com.neko.camera_gps_map.common.base


import LocalKey
import android.Manifest
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_AUDIO
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.annotation.SuppressLint
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.MainThread
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.ime
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.doOnAttach
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.neko.camera_gps_map.R
import com.neko.camera_gps_map.common.ext.createContext
import com.neko.camera_gps_map.common.ext.dpToPx
import com.neko.camera_gps_map.common.ext.hasPermissions
import com.neko.camera_gps_map.common.ext.storage
import com.neko.camera_gps_map.common.other.Constant.NOTIFICATION_PERMISSION
import com.neko.camera_gps_map.databinding.ProgressBinding
import com.neko.camera_gps_map.di.CoroutineLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

abstract class BaseActivity<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater) -> VB, private val shouldPadding: () -> Boolean
) : AppCompatActivity() {
    lateinit var binding: VB
    val activityScope: CoroutineLauncher by lazy {
        return@lazy CoroutineLauncher()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        bindingInflater
        binding = bindingInflater.invoke(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        binding.root.doOnAttach {
            ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
                val statusBarResId =
                    resources.getIdentifier("status_bar_height", "dimen", "android")
                val statusBarHeight = if (shouldPadding.invoke()) {
                    if (statusBarResId > 0) resources.getDimensionPixelSize(statusBarResId) else dpToPx(
                        24
                    ).toInt()
                } else {
                    0
                }

                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

                val imeHeight = if (insets.isVisible(ime())) insets.getInsets(ime()).bottom else 0
                v.setPadding(
                    systemBars.left, statusBarHeight, systemBars.right, systemBars.bottom
                )
                insets
            }

        }


        initView()
        observeData()
        initRecyclerview()
        hideNavigationBar()
    }

    fun showProgress(isShow: Boolean, isAds: Boolean = false) {
        (binding.root as? ViewGroup)?.showProgress(isShow, layoutInflater, isAds)
    }

    override fun onResume() {
        super.onResume()
        binding.root.requestApplyInsets()
    }


    open fun observeData() {

    }

    open fun initRecyclerview() {

    }


    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }


    protected fun changeBackPressCallBack(action: () -> Unit) {
        val callback: OnBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                action.invoke()
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }


    override fun applyOverrideConfiguration(overrideConfiguration: Configuration?) {
        if (overrideConfiguration != null) {
            val uiMode = overrideConfiguration.uiMode
            overrideConfiguration.setTo(baseContext.resources.configuration)
            overrideConfiguration.uiMode = uiMode
        }
        super.applyOverrideConfiguration(overrideConfiguration)
    }

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(
        newBase.createContext(
            Locale(
                storage.get(LocalKey.AppLanguage)
            )
        )
    )

    fun toastDefault(res: Int) {
        Toast.makeText(this, res, Toast.LENGTH_SHORT).show()
    }

    fun toast(res: Int) {
        val inflater = layoutInflater
        val layout = inflater.inflate(R.layout.custom_toast, null)
        val toast = Toast.makeText(
            this@BaseActivity, res, Toast.LENGTH_SHORT
        )
        toast.view = layout
        val textview: TextView = layout.findViewById(R.id.tv_toast)
        textview.text = getString(res)
        toast.setGravity(Gravity.CENTER or Gravity.CENTER_HORIZONTAL, 0, 0)
        toast.show()
        val handler = Handler()
        handler.postDelayed({ toast.cancel() }, 1400)
    }

    fun hideNavigationBar() {
        val decorView = window.decorView
        val uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        decorView.systemUiVisibility = uiOptions

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.setSystemBarsAppearance(
                0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else {
            val windowInsetController = ViewCompat.getWindowInsetsController(window.decorView)
            windowInsetController?.isAppearanceLightStatusBars = false // or false
        }
    }

    open fun networkListener(isHas: Boolean) {}


    open fun fullScreenCall() {
        //for new api versions.
        val decorView: View = window.decorView
        val uiOptions: Int =
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        decorView.systemUiVisibility = uiOptions
    }

    abstract fun initView()
    open fun onPermissionGranted(permissions: Map<String, Boolean>) {}

    open fun onPermissionDenied(permissions: Map<String, Boolean>) {}
    open fun onActivityResultRequest(
        result: ActivityResult?
    ) {
    }

    val permissionsResult =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions.entries.all { it.value }) {
                onPermissionGranted(permissions)
            } else {
                onPermissionDenied(permissions)
            }
        }

    val requestResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            Log.d("TAG", "result" + result.resultCode)
            onActivityResultRequest(result)
        }
}

private fun BaseActivity<*>.requestAudioPermission(permission: Array<String>) {
    permissionsResult.launch(permission)
}

@SuppressLint("InvalidWakeLockTag", "WakelockTimeout")
fun Activity.turnScreenOnAndKeyguardOff() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        (getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).requestDismissKeyguard(
            this, null
        )
    } else {
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )
    }

    val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
    val wakeLock = powerManager.newWakeLock(
        PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE,
        "app:CallActivityWakeLock"
    )
    wakeLock.acquire(3000)
}

fun BaseActivity<*>.requestRingtonePermission() {
    val permissionsToRequest = mutableListOf<String>()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (!hasPermissions(arrayOf(READ_MEDIA_AUDIO))) {
            permissionsToRequest.add(READ_MEDIA_AUDIO)
        }
    } else {
        if (!hasPermissions(arrayOf(READ_EXTERNAL_STORAGE))) {
            permissionsToRequest.add(READ_EXTERNAL_STORAGE)
        }
    }

    if (permissionsToRequest.isNotEmpty()) {
        requestAudioPermission(permissionsToRequest.toTypedArray())
    } else {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onPermissionGranted(mapOf(READ_MEDIA_IMAGES to true))
        } else {
            onPermissionGranted(mapOf(READ_EXTERNAL_STORAGE to true))
        }
    }
}

fun BaseActivity<*>.requestOverlay(requestCode: Int) {
    val intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:$packageName".toUri()
    )
    setResult(requestCode, intent)
    startActivity(intent)
}

fun BaseActivity<*>.requestStoragePermission() {
    val permissionsToRequest = mutableListOf<String>()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        if (!hasPermissions(
                arrayOf(
                    READ_MEDIA_IMAGES, READ_MEDIA_VISUAL_USER_SELECTED
                )
            )
        ) {
            permissionsToRequest.add(READ_MEDIA_IMAGES)
            permissionsToRequest.add(READ_MEDIA_VISUAL_USER_SELECTED)
        }
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (!hasPermissions(arrayOf(READ_MEDIA_IMAGES))) {
            permissionsToRequest.add(READ_MEDIA_IMAGES)
        }
    } else {
        if (!hasPermissions(arrayOf(READ_EXTERNAL_STORAGE))) {
            permissionsToRequest.add(READ_EXTERNAL_STORAGE)
        }
    }

    if (permissionsToRequest.isNotEmpty()) {
        requestPermission(permissionsToRequest.toTypedArray())
    } else {
        onPermissionGranted(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                mapOf(READ_MEDIA_VISUAL_USER_SELECTED to true)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                mapOf(READ_MEDIA_IMAGES to true)
            } else {
                mapOf(READ_EXTERNAL_STORAGE to true)
            }
        )
    }
}

fun BaseActivity<*>.requestStoragePermissionForRecord() {
    val permissionsToRequest = mutableListOf<String>()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (!hasPermissions(arrayOf(READ_MEDIA_IMAGES))) {
            permissionsToRequest.add(READ_MEDIA_IMAGES)
        }
    } else {
        if (!hasPermissions(arrayOf(READ_EXTERNAL_STORAGE))) {
            permissionsToRequest.add(READ_EXTERNAL_STORAGE)
        }
    }

    if (permissionsToRequest.isNotEmpty()) {
        requestPermission(permissionsToRequest.toTypedArray())
    } else {
        onPermissionGranted(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                mapOf(READ_MEDIA_IMAGES to true)
            } else {
                mapOf(READ_EXTERNAL_STORAGE to true)
            }
        )
    }
}

private fun BaseActivity<*>.requestPermission(permissions: Array<String>) {
    permissionsResult.launch(permissions)
}

fun BaseActivity<*>.requestSpecialPermission(intent: Intent) {
    requestResult.launch(intent)
}

fun BaseActivity<*>.requestNotificationPermission(action: () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        permissionsResult.launch(arrayOf(NOTIFICATION_PERMISSION))
    } else {
        action.invoke()
    }
}


fun BaseActivity<*>.requestRecordAudioPermission() {
    val permissionsToRequest = mutableListOf<String>()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        if (!hasPermissions(arrayOf(Manifest.permission.RECORD_AUDIO))) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }
    }

    if (permissionsToRequest.isNotEmpty()) {
        requestPermission(permissionsToRequest.toTypedArray())
    } else {
        onPermissionGranted(
            mapOf(
                Manifest.permission.RECORD_AUDIO to true
            )
        )
    }
}

fun BaseActivity<*>.requestContactsPermission() {
    val permissionsToRequest = mutableListOf<String>()

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        if (!hasPermissions(
                arrayOf(
                    Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE
                )
            )
        ) {
            permissionsToRequest.add(Manifest.permission.READ_CONTACTS)
            permissionsToRequest.add(Manifest.permission.CALL_PHONE)
        }
    }

    if (permissionsToRequest.isNotEmpty()) {
        requestPermission(permissionsToRequest.toTypedArray())
    } else {
        onPermissionGranted(
            mapOf(
                Manifest.permission.READ_CONTACTS to true,
                Manifest.permission.CALL_PHONE to true,
            )
        )
    }
}


@Synchronized
@MainThread
fun BaseActivity<*>.showCustomAlertDialog(alertData: AlertData) {
    this.lifecycleScope.launch(Dispatchers.Main) {
        BaseAlertDialog(this@showCustomAlertDialog, alertData)
    }
}

@MainThread
fun AppCompatActivity.launch(
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    block: suspend CoroutineScope.() -> Unit
): Job = lifecycleScope.launch(context, start, block)


@MainThread
@Synchronized
fun ViewGroup.showProgress(
    isShow: Boolean,
    layoutInflater: LayoutInflater,
    isAds: Boolean = false,
) {
    if (isShow) {
        if (this.findViewById<LinearLayout>(R.id.progressView) != null) return
        val progressView = ProgressBinding.inflate(layoutInflater)
        addView(
            progressView.root, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        progressView.titleLoading.text =
            if (isAds) context.getString(R.string.loading_please_wait) else " "
    } else {
        this.findViewById<LinearLayout>(R.id.progressView)?.let {
            this.removeView(it)
        }
    }
}
package com.neko.camera_gps_map.common.base

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.hilt.work.HiltWorkerFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.Configuration
import androidx.work.WorkManager
import com.neko.camera_gps_map.BuildConfig
import com.neko.camera_gps_map.common.network.CheckConnection
import com.neko.camera_gps_map.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {
    @Volatile
    var currentActivity: Activity? = null

    companion object {
        lateinit var app: App
            private set
    }

    @Inject
    lateinit var checkConnection: CheckConnection

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @ApplicationScope
    lateinit var applicationScope:CoroutineScope

    private val _isNetworkAvailable = MutableStateFlow(false)
    val isNetworkAvailable: StateFlow<Boolean> get() = _isNetworkAvailable


    override fun onCreate() {
        super.onCreate()
        checkConnection.registerForNetworkUpdates()
        observerNetworkConnection()
        val lifecycleEventObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                }

                Lifecycle.Event.ON_RESUME -> {
                }

                Lifecycle.Event.ON_PAUSE -> {
                }

                Lifecycle.Event.ON_STOP -> {
                }

                Lifecycle.Event.ON_CREATE -> {

                }

                Lifecycle.Event.ON_DESTROY -> {
                }

                else -> {

                }
            }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(lifecycleEventObserver)
        registerActivityLifecycleCallbacks(AppLifecycleCallbacks())

        val config = if (BuildConfig.DEBUG) {
            Configuration.Builder().setMinimumLoggingLevel(Log.DEBUG)
                .setWorkerFactory(workerFactory).build()
        } else {
            Configuration.Builder().setMinimumLoggingLevel(Log.INFO).setWorkerFactory(workerFactory)
                .build()
        }
        WorkManager.initialize(this, config)

    }
    private fun observerNetworkConnection() {
        applicationScope.launch {
            checkConnection.networkStateChange.collect {
                _isNetworkAvailable.value = it
            }
        }
    }
    override fun onTerminate() {
        super.onTerminate()
        checkConnection.unregisterForNetworkUpdates()
    }

    inner class AppLifecycleCallbacks : ActivityLifecycleCallbacks {
        @RequiresApi(Build.VERSION_CODES.Q)
        override fun onActivityCreated(activity: Activity, bundle: Bundle?) {
        }

        override fun onActivityStarted(activity: Activity) {
            currentActivity = activity
        }

        override fun onActivityResumed(activity: Activity) {
        }

        override fun onActivityPaused(activity: Activity) {
        }

        override fun onActivityStopped(activity: Activity) {
        }

        override fun onActivitySaveInstanceState(activity: Activity, bundle: Bundle) {}

        @RequiresApi(Build.VERSION_CODES.Q)
        override fun onActivityDestroyed(activity: Activity) {

//            AppLog.d("TAG", "onActivityDestroyed: ")
//            logCurrentTasks(this@App)

        }
    }

}
package com.neko.camera_gps_map.common.base

import androidx.lifecycle.ViewModel
import com.neko.camera_gps_map.common.ext.SingleLiveEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
open class BaseViewModel @Inject constructor() : ViewModel() {
    val progress = SingleLiveEvent<Boolean>()


    fun showProgress(isShow: Boolean) {
        progress.value = isShow
    }
}
package com.neko.camera_gps_map.common.other

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

@ChecksSdkIntAtLeast(api = 30)
fun buildMin30(): Boolean = Build.VERSION.SDK_INT >= 30
@ChecksSdkIntAtLeast(api = 29)
fun buildMin29(): Boolean = Build.VERSION.SDK_INT >= 29
@ChecksSdkIntAtLeast(api = 28)
fun buildMin28(): Boolean = Build.VERSION.SDK_INT >= 28
@ChecksSdkIntAtLeast(api = 27)
fun buildMin27(): Boolean = Build.VERSION.SDK_INT >= 27
@ChecksSdkIntAtLeast(api = 26)
fun buildMin26(): Boolean = Build.VERSION.SDK_INT >= 26
@ChecksSdkIntAtLeast(api = 25)
fun buildMin25(): Boolean = Build.VERSION.SDK_INT >= 25
@ChecksSdkIntAtLeast(api = 24)
fun buildMin24(): Boolean = Build.VERSION.SDK_INT >= 24
@ChecksSdkIntAtLeast(api = 31)
fun buildMin31(): Boolean = Build.VERSION.SDK_INT >= 31
@ChecksSdkIntAtLeast(api = 32)
fun buildMin32(): Boolean = Build.VERSION.SDK_INT >= 32
@ChecksSdkIntAtLeast(api = 33)
fun buildMin33(): Boolean = Build.VERSION.SDK_INT >= 33
@ChecksSdkIntAtLeast(api = 34)
fun buildMin34(): Boolean = Build.VERSION.SDK_INT >= 34
@ChecksSdkIntAtLeast(api = 35)
fun buildMin35(): Boolean = Build.VERSION.SDK_INT >= 35



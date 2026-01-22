package com.neko.camera_gps_map.common.base

import android.content.Context
import com.neko.camera_gps_map.common.ext.clickSafe
import com.neko.camera_gps_map.common.ext.gone
import com.neko.camera_gps_map.common.ext.visible
import com.neko.camera_gps_map.databinding.CustomAlertDialogBinding


class BaseAlertDialog(context: Context,val alertData: AlertData) :
    BaseDialog<CustomAlertDialogBinding>(context,CustomAlertDialogBinding::inflate) {


    override fun setBackGroundDrawable() {
    }
    override fun initView() {
        binding.tvMessage.text = alertData.msg
        binding.tvTitle.text = alertData.title
        binding.tvPos.text = alertData.posTitle
        binding.tvPos.setOnClickListener {
            alertData.callback?.let { it(true) }
            dismiss()
        }

        if (alertData.nevTitle != null) {
            binding.tvNev.visible()
            binding.tvNev.text = alertData.nevTitle
            binding.tvNev.clickSafe {
                alertData.callback?.let { it(false) }
                dismiss()
            }
        } else binding.tvNev.gone()
    }


}

data class AlertData(
    val title: String = "",
    val msg: String,
    val posTitle: String,
    val nevTitle: String? = null,
    val callback: ((Boolean) -> Unit)? = null
)


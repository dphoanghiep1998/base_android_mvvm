package com.neko.camera_gps_map.common.base

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.MainThread
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

typealias MyFragment = BaseFragment<*>
typealias InflateFragment<B> = (LayoutInflater, ViewGroup?, Boolean) -> B

open class BaseFragment<B : ViewBinding>(private val inflate: InflateFragment<B>) : Fragment() {
    private var _binding: B? = null

    private var backPressedCallback: OnBackPressedCallback? = null

    val binding: B
        get() = _binding ?: error("Not found binding")

    private var view: View? = null


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = inflate.invoke(inflater, container, false)

        initView()

        return this.binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                App.app.isNetworkAvailable.collect {
                    observerNetworkListener(it)
                }
            }
        }
    }

    val permissionsResult =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions.entries.all { it.value }) {
                onPermissionGranted(permissions)
            } else {
                onPermissionDenied(permissions)
            }
        }

    open fun onPermissionGranted(permissions: Map<String, Boolean>) {}

    open fun onPermissionDenied(permissions: Map<String, Boolean>) {}

    open fun onBackPress(action: () -> Unit) {
        backPressedCallback?.isEnabled = false

        backPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                action.invoke()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, backPressedCallback!!)
    }

    fun isDestroyed(): Boolean = _binding == null

    override fun onDestroyView() {
        super.onDestroyView()
        backPressedCallback?.remove()
        _binding = null
    }

    var shouldReloadView: Boolean = false


    open fun initView() {}

    open fun observerNetworkListener(isHas: Boolean) {}
}

abstract class BaseVMFragment<B : ViewBinding, VM : BaseViewModel>(inflate: InflateFragment<B>) :
    BaseFragment<B>(inflate) {
    abstract val viewModel: VM
}

@MainThread
fun MyFragment.launch(
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    block: suspend CoroutineScope.() -> Unit,
): Job = lifecycleScope.launch(context, start, block)



private fun BaseFragment<*>.requestPermission(permissions: Array<String>) {
    permissionsResult.launch(permissions)
}


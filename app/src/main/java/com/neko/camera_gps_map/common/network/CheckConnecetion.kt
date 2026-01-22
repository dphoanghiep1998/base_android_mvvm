package com.neko.camera_gps_map.common.network

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.lifecycle.LiveData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckConnection @Inject constructor(private val cm: ConnectivityManager) :
    LiveData<Boolean>() {

    private var isAvailable = false

    private val _networkStateChange = MutableStateFlow(isAvailable)
    val networkStateChange: StateFlow<Boolean> = _networkStateChange

    private val validNetworks = mutableSetOf<Network>()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {

        override fun onAvailable(network: Network) {}

        override fun onLost(network: Network) {
            validNetworks.remove(network)
            updateNetworkState()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            val hasInternetCapability =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isValidated =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

            if (hasInternetCapability && isValidated) {
                validNetworks.add(network)
            } else {
                validNetworks.remove(network)
            }
            updateNetworkState()
        }
    }

    private val networkRequest: NetworkRequest by lazy {
        NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .build()
    }

    fun registerForNetworkUpdates() {
        cm.registerNetworkCallback(networkRequest, networkCallback)

        val activeNetwork = cm.activeNetwork
        val networkCapabilities = cm.getNetworkCapabilities(activeNetwork)
        if (networkCapabilities != null) {
            val hasInternetCapability =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isValidated =
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

            if (hasInternetCapability && isValidated) {
                validNetworks.add(activeNetwork!!)
            }
        }
        updateNetworkState()
    }

    fun unregisterForNetworkUpdates() {
        cm.unregisterNetworkCallback(networkCallback)
        validNetworks.clear()
    }

    private fun updateNetworkState() {
        val currentStatus = validNetworks.isNotEmpty()
        if (isAvailable != currentStatus) {
            isAvailable = currentStatus
            Log.d("INTERNET_STATUS", "Network available: $isAvailable")
            _networkStateChange.value = isAvailable
        }
    }

}
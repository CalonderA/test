package com.project.my_way_pro_kotlin.ui.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

enum class ConnectivityStatus {
    Available,
    Unavailable
}

@Composable
fun rememberConnectivityStatus(): ConnectivityStatus {
    val context = LocalContext.current
    var status by remember { mutableStateOf(context.isCurrentlyConnected()) }

    DisposableEffect(context) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                status = ConnectivityStatus.Available
            }

            override fun onLost(network: Network) {
                status = ConnectivityStatus.Unavailable
            }
        }

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(callback)
            } else {
                connectivityManager.registerNetworkCallback(
                    NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build(),
                    callback
                )
            }
        }.onFailure {
            status = ConnectivityStatus.Unavailable
        }

        onDispose {
            runCatching {
                connectivityManager.unregisterNetworkCallback(callback)
            }
        }
    }

    return status
}

private fun Context.isCurrentlyConnected(): ConnectivityStatus {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val network = connectivityManager.activeNetwork ?: return ConnectivityStatus.Unavailable
        val capabilities = connectivityManager.getNetworkCapabilities(network)
            ?: return ConnectivityStatus.Unavailable
        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        if (hasInternet) ConnectivityStatus.Available else ConnectivityStatus.Unavailable
    } else {
        @Suppress("DEPRECATION")
        val info = connectivityManager.activeNetworkInfo
        if (info != null && info.isConnected) ConnectivityStatus.Available else ConnectivityStatus.Unavailable
    }
}


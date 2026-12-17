package com.orionst.homebookkeeper.di

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.orionst.homebookkeeper.feature.scanner.data.MlKitBookTextRecognizer

class AppContainer(context: Context) {
    private val platform = AndroidPlatform(context)
    val graph = LibraryGraph(platform)
    val recognizer = MlKitBookTextRecognizer(context)

    init {
        platform.schedulePolling()
        context
            .getSystemService(ConnectivityManager::class.java)
            .registerDefaultNetworkCallback(
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = graph.workspace.syncNow()
                }
            )
    }
}

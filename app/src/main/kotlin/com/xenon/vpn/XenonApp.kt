package com.xenon.vpn

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.vpn.XenonVpnService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class XenonApp : Application() {
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        setupAutoConnectWifi()
    }

    private fun setupAutoConnectWifi() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
            
        cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                super.onAvailable(network)
                scope.launch {
                    try {
                        val prefs = Prefs(this@XenonApp)
                        val autoConnect = prefs.getAutoConnectWifi()
                        if (autoConnect && XenonVpnService.currentStatus != "CONNECTED") {
                            val selectedId = prefs.getSelectedServer()
                            val userJsonStr = prefs.getUserJson()
                            
                            if (selectedId != null && userJsonStr != null) {
                                val userJson = JSONObject(userJsonStr)
                                val servers = userJson.optJSONArray("servers") ?: return@launch
                                var selectedServer: JSONObject? = null
                                
                                for (i in 0 until servers.length()) {
                                    val s = servers.optJSONObject(i)
                                    if (s?.optString("id") == selectedId) {
                                        selectedServer = s
                                        break
                                    }
                                }
                                
                                if (selectedServer != null) {
                                    val batterySaver = prefs.getBatterySaver()
                                    val intent = Intent(this@XenonApp, XenonVpnService::class.java).apply {
                                        action = XenonVpnService.ACTION_CONNECT
                                        putExtra("serverId", selectedServer.optString("id"))
                                        putExtra("serverName", selectedServer.optString("name"))
                                        putExtra("protocol", selectedServer.optString("mode", "v2ray"))
                                        putExtra("config", selectedServer.optString("config"))
                                        putExtra("link", selectedServer.optString("link"))
                                        putExtra("host", selectedServer.optString("host"))
                                        putExtra("port", selectedServer.optInt("port", 22))
                                        putExtra("user", selectedServer.optString("username"))
                                        putExtra("password", selectedServer.optString("password"))
                                        putExtra("batterySaver", batterySaver)
                                    }
                                    androidx.core.content.ContextCompat.startForegroundService(this@XenonApp, intent)
                                    Log.d("XenonApp", "Auto-connecting to WiFi")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })
    }
}

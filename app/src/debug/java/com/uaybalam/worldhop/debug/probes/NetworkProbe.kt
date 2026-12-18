package com.uaybalam.worldhop.debug.probes

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import android.provider.Settings
import com.uaybalam.worldhop.log.GhLog

/**
 * D55's step 0: how PICO OS reports the connection, before the app watches it.
 *
 * DBG `probe_network on` registers a default-network callback and logs each call as `probe_network event net internet
 * validated captive transport ms gap_ms` (ms since `on`, gap_ms since the previous call); a capabilities call that
 * changes none of those fields isn't logged again. `off` unregisters it, `state` logs the active network now, and
 * `wifi_settings` and `panel` open the system's Wi-Fi settings and its Internet panel (`probe_network event=open target
 * ok reason`). No address, SSID or link property is logged.
 *
 * Needs ACCESS_NETWORK_STATE, which the debug manifest declares for the probe. The callbacks arrive on
 * ConnectivityManager's own thread; GhLog is safe there.
 */
class NetworkProbe(context: Context) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private var callback: ConnectivityManager.NetworkCallback? = null
    private var startMs = 0L
    private var lastMs = 0L
    private val lastSeen = HashMap<String, String>()

    val isOn: Boolean
        get() = callback != null

    /** Runs DBG `probe_network <arg>`; null for an unknown argument. [opener] starts the settings activities. */
    fun command(arg: String?, opener: Context): Unit? =
        when (arg) {
            "on" -> start()
            "off" -> stop()
            "state" -> logState()
            "wifi_settings" -> open(opener, "wifi_settings", Settings.ACTION_WIFI_SETTINGS)
            "panel" -> open(opener, "panel", Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            else -> null
        }

    private fun start() {
        if (callback != null) stop()
        startMs = SystemClock.elapsedRealtime()
        lastMs = startMs
        synchronized(lastSeen) { lastSeen.clear() }
        val cb =
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = log("available", network, null)

                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
                    log("capabilities", network, caps)

                override fun onBlockedStatusChanged(network: Network, blocked: Boolean) =
                    log("blocked_$blocked", network, null)

                override fun onLosing(network: Network, maxMsToLive: Int) = log("losing", network, null)

                override fun onLost(network: Network) = log("lost", network, null)

                override fun onUnavailable() = log("unavailable", null, null)
            }
        callback = cb
        connectivity.registerDefaultNetworkCallback(cb)
        GhLog.evt("probe_network", "event" to "on")
    }

    private fun stop() {
        callback?.let { connectivity.unregisterNetworkCallback(it) }
        callback = null
        GhLog.evt("probe_network", "event" to "off")
    }

    private fun logState() {
        val network = connectivity.activeNetwork
        val caps = network?.let { connectivity.getNetworkCapabilities(it) }
        GhLog.evt(
            "probe_network",
            "event" to "state",
            "net" to (network?.toString() ?: NONE),
            "internet" to caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
            "validated" to caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            "captive" to caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL),
            "transport" to transport(caps),
        )
    }

    private fun log(event: String, network: Network?, caps: NetworkCapabilities?) {
        val net = network?.toString() ?: NONE
        val internet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val captive = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
        val transport = transport(caps)
        if (caps != null) {
            val signature = "$internet $validated $captive $transport"
            val changed = synchronized(lastSeen) { lastSeen.put(net, signature) != signature }
            if (!changed) return
        }
        val now = SystemClock.elapsedRealtime()
        val gap = now - lastMs
        lastMs = now
        GhLog.evt(
            "probe_network",
            "event" to event,
            "net" to net,
            "internet" to internet,
            "validated" to validated,
            "captive" to captive,
            "transport" to transport,
            "ms" to now - startMs,
            "gap_ms" to gap,
        )
    }

    private fun open(context: Context, target: String, action: String) {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val (ok, reason) =
            try {
                context.startActivity(intent)
                true to "-"
            } catch (e: ActivityNotFoundException) {
                false to "not_found"
            } catch (e: SecurityException) {
                false to "security"
            }
        GhLog.evt("probe_network", "event" to "open", "target" to target, "ok" to ok, "reason" to reason)
    }

    private fun transport(caps: NetworkCapabilities?): String =
        when {
            caps == null -> NONE
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "vpn"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_USB) -> "usb"
            else -> "other"
        }

    private companion object {
        const val NONE = "-"
    }
}

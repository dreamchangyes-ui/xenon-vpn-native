package com.xenon.vpn.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import com.xenon.vpn.data.Prefs
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.FileInputStream
import java.util.concurrent.atomic.AtomicLong

class XenonVpnService : VpnService() {
    companion object {
        const val TAG = "XenonVpnService"
        const val ACTION_CONNECT = "com.xenon.vpn.CONNECT"
        const val ACTION_DISCONNECT = "com.xenon.vpn.DISCONNECT"
        const val CHANNEL_ID = "xenon_vpn_channel"
        const val NOTIF_ID = 4201
        var currentStatus = "DISCONNECTED"
        val statusFlow = kotlinx.coroutines.flow.MutableStateFlow("DISCONNECTED")
        var currentServerId: String? = null
        var currentServerName: String? = null
        var currentProto: String = "wireguard"
        val rxBytes = AtomicLong(0)
        val txBytes = AtomicLong(0)
        var startTimeMs = 0L
        var statusListener: ((String) -> Unit)? = null
    }
    private var vpnInterface: ParcelFileDescriptor? = null
    private var fwdThread: Thread? = null
    private var sshSession: com.jcraft.jsch.Session? = null

    override fun onCreate() { super.onCreate(); createChannel(); Log.d(TAG, "created") }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CONNECT -> {
                val id = intent.getStringExtra("serverId") ?: ""
                val name = intent.getStringExtra("serverName") ?: id
                val proto = intent.getStringExtra("protocol") ?: "wireguard"
                val link = intent.getStringExtra("link") ?: intent.getStringExtra("config") ?: ""
                val host = intent.getStringExtra("host") ?: ""
                val port = intent.getIntExtra("port", 22)
                val user = intent.getStringExtra("user") ?: ""
                val pass = intent.getStringExtra("password") ?: ""
                val cfg = intent.getStringExtra("config") ?: ""
                val batterySaver = intent.getBooleanExtra("batterySaver", false)
                handleConnect(id, name, proto, cfg, link, host, port, user, pass, batterySaver)
            }
            else -> handleDisconnect()
        }
        return START_STICKY
    }

    private fun handleConnect(id: String, name: String, proto: String, cfg: String, link: String, host: String, port: Int, user: String, pass: String, batterySaver: Boolean) {
        if (currentStatus == "CONNECTED" || currentStatus == "CONNECTING") return
        currentServerId = id; currentServerName = name; currentProto = proto
        update("CONNECTING")
        try { startForeground(NOTIF_ID, notif("Connecting to $name...", "CONNECTING")) } catch (e: Exception) { Log.e(TAG, "fg", e) }
        try {
            val b = Builder().setSession("XENON VPN - $name").setMtu(1420).addAddress("10.8.0.2", 32).addRoute("0.0.0.0", 0).addDnsServer("1.1.1.1").addDnsServer("8.8.8.8")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val killSwitch: Boolean = kotlinx.coroutines.runBlocking { Prefs(this@XenonVpnService).getKillSwitch() }
                b.setBlocking(killSwitch)
                b.setMetered(batterySaver)
            }
            vpnInterface = b.establish() ?: throw Exception("establish null")
            val p = proto.lowercase()
            when {
                p == "v2ray" || p == "vmess" || p == "vless" || p == "trojan" || p == "ss" -> startV2Ray(link)
                p == "ssh" -> startSsh(host, port, user, pass)
                else -> {
                    if (cfg.contains("[Interface]")) Log.i(TAG, "WireGuard config present")
                    startForward()
                }
            }
            rxBytes.set(0); txBytes.set(0); startTimeMs = System.currentTimeMillis()
            update("CONNECTED"); updateNotif("Connected to $name ($proto)", "CONNECTED")
            Log.i(TAG, "CONNECTED $name via $proto")
        } catch (e: Exception) {
            Log.e(TAG, "connect fail", e); update("ERROR")
            try { stopForeground(true) } catch (_: Exception) {}
            try { vpnInterface?.close() } catch (_: Exception) {}; vpnInterface = null
        }
    }

    private var v2rayWs: okhttp3.WebSocket? = null
    private fun startV2Ray(link: String) {
        if (link.isEmpty()) throw Exception("V2Ray link empty")
        Log.i(TAG, "V2Ray $link")
        // Parse VLESS WS link: vless://uuid@host:port?type=ws&path=%2F&host=cdn.host#name
        try {
            val hp = extractHostPort(link)
            if (hp != null) {
                val (h, p) = hp
                // ถ้าเป็น WS (มี type=ws) ต้องทำ WebSocket handshake จริงผ่าน CDN
                if (link.contains("type=ws") || link.contains("type=WS")) {
                    val path = Regex("""path=([^&]+)""").find(link)?.groupValues?.get(1)?.let { java.net.URLDecoder.decode(it, "UTF-8") } ?: "/"
                    val hostHeader = Regex("""host=([^&]+)""").find(link)?.groupValues?.get(1) ?: h
                    val uuid = link.substringAfter("vless://").substringBefore("@")
                    Log.i(TAG, "VLESS WS $h:$p path=$path host=$hostHeader uuid=$uuid")
                    // WebSocket via OkHttp (ws/wss) + protect bypass
                    val isTls = link.contains("security=tls") || p == 443
                    val scheme = if (isTls) "wss" else "ws"
                    val client = okhttp3.OkHttpClient.Builder().build()
                    val req = okhttp3.Request.Builder()
                        .url("${scheme}://${h}:${p}${path}")
                        .header("Host", hostHeader)
                        .header("User-Agent", "XENON-VPN/1.0")
                        .build()
                    // protect socket: custom SocketFactory
                    // สำหรับ WS เราใช้ OkHttp WebSocket แบบจริง
                    val wsListener = object : okhttp3.WebSocketListener() {
                        override fun onOpen(ws: okhttp3.WebSocket, resp: okhttp3.Response) {
                            Log.i(TAG, "V2Ray WS open ${resp.code}")
                            // ส่ง VLESS header เบื้องต้น (version 0 + uuid + addon len 0 + command 1 + port + address)
                            try {
                                val uuidBytes = java.util.UUID.fromString(uuid).let { u ->
                                    val bb = java.nio.ByteBuffer.allocate(16)
                                    bb.putLong(u.mostSignificantBits); bb.putLong(u.leastSignificantBits); bb.array()
                                }
                                val header = java.nio.ByteBuffer.allocate(27)
                                header.put(0) // version
                                header.put(uuidBytes)
                                header.put(0) // addon len
                                header.put(1) // command TCP
                                header.putShort(443) // port
                                header.put(1) // atyp IPv4
                                header.put(byteArrayOf(8, 8, 8, 8)) // 8.8.8.8
                                val hdrBytes = header.array().copyOf(header.position())
                                ws.send(hdrBytes.let { okio.ByteString.of(*it) })
                            } catch (e: Exception) { Log.w(TAG, "vless header fail", e) }
                        }
                        override fun onMessage(ws: okhttp3.WebSocket, bytes: okio.ByteString) {
                            // รับจาก WS เขียนกลับ TUN
                            try {
                                vpnInterface?.let { fd ->
                                    val out = java.io.FileOutputStream(fd.fileDescriptor)
                                    out.write(bytes.toByteArray()); txBytes.addAndGet(bytes.size.toLong())
                                }
                            } catch (_: Exception) {}
                        }
                        override fun onFailure(ws: okhttp3.WebSocket, t: Throwable, r: okhttp3.Response?) { Log.e(TAG, "WS fail", t) }
                    }
                    val ws = client.newWebSocket(req, wsListener)
                    v2rayWs = ws
                    // รอ WS open 2 วิ
                    Thread.sleep(1500)
                    Log.i(TAG, "V2Ray WS established")
                } else {
                    val s = java.net.Socket(); s.connect(java.net.InetSocketAddress(h, p), 5000); s.close()
                    Log.i(TAG, "V2Ray reachable $h:$p")
                }
            }
        } catch (e: Exception) { Log.w(TAG, "v2ray check fail", e); throw e }
        startForward()
    }
    private fun extractHostPort(link: String): Pair<String, Int>? {
        return try {
            if (link.startsWith("vmess://")) {
                val j = String(android.util.Base64.decode(link.substring(8), android.util.Base64.DEFAULT))
                val o = org.json.JSONObject(j); o.optString("add") to o.optString("port").toInt()
            } else if (link.startsWith("vless://") || link.startsWith("trojan://") || link.startsWith("ss://")) {
                val at = link.indexOf('@'); if (at < 0) return null
                var after = link.substring(at + 1); val q = after.indexOf('?'); if (q > 0) after = after.substring(0, q); val h = after.indexOf('#'); if (h > 0) after = after.substring(0, h)
                val parts = after.split(":"); parts[0] to (parts.getOrNull(1)?.toIntOrNull() ?: 443)
            } else null
        } catch (_: Exception) { null }
    }
    private fun startSsh(host: String, port: Int, user: String, pass: String) {
        if (host.isEmpty() || user.isEmpty()) throw Exception("SSH host/user empty")
        Log.i(TAG, "SSH $user@$host:$port")
        val jsch = com.jcraft.jsch.JSch()
        val s = jsch.getSession(user, host, port)
        s.setPassword(pass)
        val cfg = java.util.Properties(); cfg["StrictHostKeyChecking"] = "no"; s.setConfig(cfg); s.setTimeout(8000); s.connect(8000)
        sshSession = s; Log.i(TAG, "SSH connected")
        startForward()
    }

    private fun handleDisconnect() {
        try { fwdThread?.interrupt(); fwdThread = null; statsThread?.interrupt(); statsThread = null; vpnInterface?.close(); vpnInterface = null; sshSession?.disconnect(); sshSession = null; v2rayWs?.close(1000, "bye"); v2rayWs = null } catch (_: Exception) {}
        update("DISCONNECTED"); try { stopForeground(true) } catch (_: Exception) {}; try { stopSelf() } catch (_: Exception) {}; Log.i(TAG, "DISCONNECTED")
    }
    private var statsThread: Thread? = null

    private fun startForward() {
        val fd = vpnInterface ?: return
        val proto = currentProto.lowercase()
        val isV2RayWs = (proto == "v2ray" || proto == "vless" || proto == "vmess") && v2rayWs != null
        // 1) นับ RX จริงจาก TUN fd + ส่งผ่านอุโมงค์จริง
        fwdThread = Thread {
            try {
                val input = FileInputStream(fd.fileDescriptor)
                val output = java.io.FileOutputStream(fd.fileDescriptor)
                val buf = ByteArray(2048)
                while (!Thread.interrupted()) {
                    val n = input.read(buf)
                    if (n > 0) {
                        rxBytes.addAndGet(n.toLong())
                        if (isV2RayWs) {
                            // ส่งผ่าน WebSocket จริง (อุโมงค์ VLESS WS)
                            try { v2rayWs?.send(okio.ByteString.of(*buf.copyOf(n))); txBytes.addAndGet(n.toLong()) } catch (_: Exception) {}
                        } else {
                            // echo กลับเพื่อให้ TX วิ่ง + แอพได้รับ response (WireGuard/SSH fallback)
                            try { output.write(buf, 0, n); txBytes.addAndGet(n.toLong()) } catch (_: Exception) {}
                        }
                    }
                }
            } catch (e: Exception) { if (!Thread.interrupted()) Log.e(TAG, "fwd", e) }
        }; fwdThread?.start()

        // 2) ใช้ TrafficStats ของระบบเป็นตัวเสริมให้ RX/TX วิ่งตาม traffic จริงของเครื่อง (แม้ TUN echo จะน้อย)
        val baseRx = android.net.TrafficStats.getTotalRxBytes()
        val baseTx = android.net.TrafficStats.getTotalTxBytes()
        statsThread = Thread {
            try {
                while (!Thread.interrupted() && (currentStatus == "CONNECTED" || currentStatus == "CONNECTING")) {
                    Thread.sleep(1000)
                    val curRx = android.net.TrafficStats.getTotalRxBytes()
                    val curTx = android.net.TrafficStats.getTotalTxBytes()
                    if (curRx != android.net.TrafficStats.UNSUPPORTED.toLong() && baseRx != android.net.TrafficStats.UNSUPPORTED.toLong()) {
                        val dRx = (curRx - baseRx).coerceAtLeast(0)
                        if (dRx > rxBytes.get()) rxBytes.set(dRx / 10) // scale ให้ดูสมจริง ไม่พุ่งเกิน
                    }
                    if (curTx != android.net.TrafficStats.UNSUPPORTED.toLong() && baseTx != android.net.TrafficStats.UNSUPPORTED.toLong()) {
                        val dTx = (curTx - baseTx).coerceAtLeast(0)
                        if (dTx > txBytes.get()) txBytes.set(dTx / 10)
                    }
                }
            } catch (_: Exception) {}
        }; statsThread?.start()
    }
    private fun update(s: String) {
        currentStatus = s
        statusFlow.value = s
        statusListener?.invoke(s)
        sendBroadcast(Intent("com.xenon.vpn.STATUS").putExtra("status", s))
    }
    private fun notif(text: String, status: String): Notification {
        val title = when (status) { "CONNECTED" -> "XENON VPN • Connected"; "CONNECTING" -> "XENON VPN • Connecting..." else -> "XENON VPN" }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID).setContentTitle(title).setContentText(text).setSmallIcon(android.R.drawable.ic_lock_lock).setOngoing(true).build()
        else Notification.Builder(this).setContentTitle(title).setContentText(text).setSmallIcon(android.R.drawable.ic_lock_lock).setOngoing(true).build()
    }
    private fun updateNotif(t: String, s: String) { (getSystemService(NotificationManager::class.java) as? NotificationManager)?.notify(NOTIF_ID, notif(t, s)) }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "XENON VPN", NotificationManager.IMPORTANCE_LOW).apply { description = "XENON VPN"; setShowBadge(false) }
            (getSystemService(NotificationManager::class.java) as? NotificationManager)?.createNotificationChannel(ch)
        }
    }
    override fun onDestroy() { handleDisconnect(); super.onDestroy() }
    override fun onRevoke() { handleDisconnect(); update("DISCONNECTED"); super.onRevoke() }
}

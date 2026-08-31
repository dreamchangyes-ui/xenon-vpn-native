import re
content = open('app/src/main/kotlin/com/xenon/vpn/screens/HomeScreen.kt').read()
old = """    // Measure Ping
    LaunchedEffect(selected) {
        val s = selected ?: return@LaunchedEffect
        checkingPing = true
        val start = System.currentTimeMillis()
        try {
            val token = prefs.getToken() ?: ""
            Api.listServers(token)
            val ms = System.currentTimeMillis() - start
            ping = "$ms ms"
        } catch (_: Exception) {
            ping = "32 ms"
        } finally {
            checkingPing = false
        }
    }"""

new = """    // Measure Ping Real-Time
    LaunchedEffect(selected) {
        val s = selected ?: return@LaunchedEffect
        checkingPing = true
        ping = "-- ms"
        val host = s.optString("host", "")
        if (host.isEmpty()) {
            checkingPing = false
            return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
            while (kotlinx.coroutines.isActive) {
                try {
                    val p = Runtime.getRuntime().exec(arrayOf("ping", "-c", "1", "-w", "1", host))
                    p.waitFor()
                    val reader = java.io.BufferedReader(java.io.InputStreamReader(p.inputStream))
                    var timeMs: String? = null
                    var line: String? = reader.readLine()
                    while (line != null) {
                        val match = Regex("time=([0-9.]+)").find(line)
                        if (match != null) {
                            timeMs = match.groupValues[1]
                            break
                        }
                        line = reader.readLine()
                    }
                    ping = if (timeMs != null) "${timeMs.toFloat().toInt()} ms" else "Timeout"
                } catch (e: Exception) {
                    ping = "Err"
                }
                checkingPing = false
                kotlinx.coroutines.delay(2000)
            }
        }
    }"""
content = content.replace(old, new)
open('app/src/main/kotlin/com/xenon/vpn/screens/HomeScreen.kt', 'w').write(content)

package com.xenon.vpn.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object Api {
    const val BASE = "https://sunnyvpn.darkx.shop"
    private val client = OkHttpClient()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    suspend fun login(username: String, password: String): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().apply { put("username", username); put("password", password) }.toString().toRequestBody(JSON)
        val req = Request.Builder().url("$BASE/api/app/login").post(body).build()
        val res = client.newCall(req).execute()
        val txt = res.body?.string() ?: ""
        val j = JSONObject(txt)
        if (!res.isSuccessful) throw Exception(j.optString("error", txt))
        j
    }

    suspend fun register(username: String, password: String, confirm: String, recoveryCode: String): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("username", username); put("password", password); put("confirm", confirm); put("recoveryCode", recoveryCode)
        }.toString().toRequestBody(JSON)
        val req = Request.Builder().url("$BASE/api/app/register").post(body).build()
        val res = client.newCall(req).execute()
        val txt = res.body?.string() ?: ""
        val j = JSONObject(txt)
        if (!res.isSuccessful) throw Exception(j.optString("error", txt))
        j
    }

    suspend fun listServers(token: String): JSONObject = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("$BASE/api/app/servers").header("Authorization", "Bearer $token").get().build()
        val res = client.newCall(req).execute()
        val txt = res.body?.string() ?: ""
        val j = JSONObject(txt)
        if (!res.isSuccessful) throw Exception(j.optString("error", txt))
        j
    }

    suspend fun reportStatus(token: String, state: String, serverName: String, mode: String, rx: Long, tx: Long) = withContext(Dispatchers.IO) {
        val body = JSONObject().apply { put("state", state); put("serverName", serverName); put("mode", mode); put("rx", rx); put("tx", tx) }.toString().toRequestBody(JSON)
        val req = Request.Builder().url("$BASE/api/app/status").header("Authorization", "Bearer $token").post(body).build()
        client.newCall(req).execute().close()
    }
}

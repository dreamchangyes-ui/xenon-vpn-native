package com.xenon.vpn.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("xenon")

class Prefs(private val ctx: Context) {
    private val TOKEN = stringPreferencesKey("token")
    private val USER_JSON = stringPreferencesKey("user_json")
    private val SELECTED_SERVER = stringPreferencesKey("selected_server")

    suspend fun saveToken(t: String) { ctx.ds.edit { it[TOKEN] = t } }
    suspend fun saveUserJson(j: String) { ctx.ds.edit { it[USER_JSON] = j } }
    suspend fun getToken(): String? = ctx.ds.data.map { it[TOKEN] }.first()
    suspend fun getUserJson(): String? = ctx.ds.data.map { it[USER_JSON] }.first()
    suspend fun clear() { ctx.ds.edit { it.clear() } }

    suspend fun getSelectedServer(): String? = ctx.ds.data.map { it[SELECTED_SERVER] }.first()
    suspend fun setSelectedServer(id: String) { ctx.ds.edit { it[SELECTED_SERVER] = id } }
}

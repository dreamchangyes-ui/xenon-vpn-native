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
    private val THEME_MODE = stringPreferencesKey("theme_mode")
    private val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    private val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
    private val KILL_SWITCH = booleanPreferencesKey("kill_switch")
    private val AUTO_CONNECT_WIFI = booleanPreferencesKey("auto_connect_wifi")

    val themeModeFlow: kotlinx.coroutines.flow.Flow<String> = ctx.ds.data.map { it[THEME_MODE] ?: "system" }
    val dynamicColorFlow: kotlinx.coroutines.flow.Flow<Boolean> = ctx.ds.data.map { it[DYNAMIC_COLOR] ?: false }
    val batterySaverFlow: kotlinx.coroutines.flow.Flow<Boolean> = ctx.ds.data.map { it[BATTERY_SAVER] ?: false }
    val killSwitchFlow: kotlinx.coroutines.flow.Flow<Boolean> = ctx.ds.data.map { it[KILL_SWITCH] ?: true }
    val autoConnectWifiFlow: kotlinx.coroutines.flow.Flow<Boolean> = ctx.ds.data.map { it[AUTO_CONNECT_WIFI] ?: false }

    suspend fun saveToken(t: String) { ctx.ds.edit { it[TOKEN] = t } }
    suspend fun saveUserJson(j: String) { ctx.ds.edit { it[USER_JSON] = j } }
    suspend fun getToken(): String? = ctx.ds.data.map { it[TOKEN] }.first()
    suspend fun getUserJson(): String? = ctx.ds.data.map { it[USER_JSON] }.first()
    suspend fun clear() { ctx.ds.edit { it.clear() } }

    suspend fun getSelectedServer(): String? = ctx.ds.data.map { it[SELECTED_SERVER] }.first()
    suspend fun setSelectedServer(id: String) { ctx.ds.edit { it[SELECTED_SERVER] = id } }

    suspend fun getThemeMode(): String = ctx.ds.data.map { it[THEME_MODE] ?: "system" }.first()
    suspend fun setThemeMode(mode: String) { ctx.ds.edit { it[THEME_MODE] = mode } }

    suspend fun getDynamicColor(): Boolean = ctx.ds.data.map { it[DYNAMIC_COLOR] ?: false }.first()
    suspend fun setDynamicColor(enabled: Boolean) { ctx.ds.edit { it[DYNAMIC_COLOR] = enabled } }

    suspend fun getBatterySaver(): Boolean = ctx.ds.data.map { it[BATTERY_SAVER] ?: false }.first()
    suspend fun setBatterySaver(enabled: Boolean) { ctx.ds.edit { it[BATTERY_SAVER] = enabled } }

    suspend fun getKillSwitch(): Boolean = ctx.ds.data.map { it[KILL_SWITCH] ?: true }.first()
    suspend fun setKillSwitch(enabled: Boolean) { ctx.ds.edit { it[KILL_SWITCH] = enabled } }

    suspend fun getAutoConnectWifi(): Boolean = ctx.ds.data.map { it[AUTO_CONNECT_WIFI] ?: false }.first()
    suspend fun setAutoConnectWifi(enabled: Boolean) { ctx.ds.edit { it[AUTO_CONNECT_WIFI] = enabled } }
}

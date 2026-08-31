package com.xenon.vpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xenon.vpn.data.Prefs
import com.xenon.vpn.ui.XenonTheme
import com.xenon.vpn.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent {
            val themeMode by prefs.themeModeFlow.collectAsState(initial = "system")
            val dynamicColorPref by prefs.dynamicColorFlow.collectAsState(initial = false)
            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()

            val isDark = when (themeMode.lowercase()) {
                "light" -> false
                "dark" -> true
                else -> isSystemDark
            }

            XenonTheme(darkTheme = isDark, dynamicColor = dynamicColorPref) {
                Surface(modifier = Modifier.fillMaxSize(), color = XenonTheme.Bg) {
                    AppNav(prefs)
                }
            }
        }
    }
}

@Composable
fun AppNav(prefs: Prefs) {
    val nav = rememberNavController()
    var start by remember { mutableStateOf("splash") }
    LaunchedEffect(Unit) {
        // เช็ค session จาก Prefs (token)
        val token = prefs.getToken()
        // splash จะ navigate เองหลัง 2.4s
    }
    NavHost(navController = nav, startDestination = start) {
        composable("splash") { SplashScreen(prefs) { dest ->
            nav.navigate(dest) { popUpTo("splash") { inclusive = true } }
        }}
        composable("login") { LoginScreen(prefs, nav) }
        composable("register") { RegisterScreen(prefs, nav) }
        composable("recovery") { RecoveryScreen(prefs, nav) }
        composable("home") { HomeScreen(prefs, nav) }
        composable("servers") { ServersScreen(prefs, nav) }
        composable("logs") { LogsScreen(prefs, nav) }
        composable("profile") { ProfileScreen(prefs, nav) }
        composable("settings") { SettingsScreen(prefs, nav) }
    }
}

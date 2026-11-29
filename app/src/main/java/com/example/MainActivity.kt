package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.AuthScreen
import com.example.auth.RegistrationPreferences
import com.example.auth.authStateFlow
import com.example.ui.screens.MainAppScaffold
import com.example.ui.theme.AtcTurgenTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtcTurgenTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var registrationPrefs by remember { mutableStateOf<RegistrationPreferences?>(null) }
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { prefs ->
            registrationPrefs = prefs
        })
    } else {
        val preferredName = registrationPrefs?.displayName?.takeIf { it.isNotBlank() }
            ?: user.displayName
            ?: "Dispetçer"
        val preferredCallsign = registrationPrefs?.callsign?.takeIf { it.isNotBlank() }
            ?: "UTAM-TWR"
        key(user.uid) {
            MainAppScaffold(
                currentUserId = user.uid,
                defaultDisplayName = preferredName,
                preferredCallsign = preferredCallsign
            )
        }
    }
}

package com.example.lightscripts

import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.lightscripts.ui.AppNavigation
import com.example.lightscripts.ui.theme.LightScriptsTheme
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Debug provider for emulator testing only
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        }

        enableEdgeToEdge()
        setContent {
            LightScriptsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    AppNavigation(Modifier.padding(padding))
                }
            }
        }
    }
}
package com.example.lightscripts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lightscripts.ui.theme.LightScriptsTheme
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.lightscripts.data.BibleRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            BibleRepository()
                .search("1 Timothy 1:17; 1 Samuel 2:16; Jeremiah 4:19; Hello 99:99")
                .forEach { Log.d("LightScripts", "${it.reference}: ${it.error ?: it.text}") }
        }
        enableEdgeToEdge()
        setContent {
            LightScriptsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LightScriptsTheme {
        Greeting("Android")
    }
}
package com.soundflux

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import com.soundflux.ui.theme.SoundFluxTheme
import com.soundflux.util.ServiceLocator
import com.soundflux.navigation.SoundFluxNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServiceLocator.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            SoundFluxTheme {
                SoundFluxRoot()
            }
        }
    }
}

@Composable
private fun SoundFluxRoot() {
    val userId = ServiceLocator.currentUserIdOrGuest()
    SoundFluxNavHost(
        userId = userId,
        modifier = Modifier.fillMaxSize()
    )
}

@Preview(showBackground = true)
@Composable
private fun SoundFluxPreview() {
    SoundFluxTheme {
        SoundFluxNavHost(
            userId = "preview",
            modifier = Modifier.fillMaxSize()
        )
    }
}
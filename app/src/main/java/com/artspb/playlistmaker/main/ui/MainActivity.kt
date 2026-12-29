package com.artspb.playlistmaker.main.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/**
 * Единственная Activity приложения, выступающая контейнером для Navigation Compose
 * и всех Composable-экранов (Уровень 3 спринта 27).
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlaylistMakerApp()
        }
    }
}

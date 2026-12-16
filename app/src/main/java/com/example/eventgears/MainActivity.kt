package com.example.eventgears

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.eventgears.ui.theme.EventGearsTheme
import data.lokal.SessionManager
import data.remote.RetrofitClient
import data.repositori.AuthRepository
import navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)
        val authRepository = AuthRepository(RetrofitClient.instance, sessionManager)

        setContent {
            EventGearsTheme {
                AppNavigation(authRepository = authRepository)
            }
        }
    }
}
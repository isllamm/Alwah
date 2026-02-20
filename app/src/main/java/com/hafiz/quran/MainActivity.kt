package com.hafiz.quran

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hafiz.quran.data.local.ProgressDataStore
import com.hafiz.quran.presentation.navigation.AppNavigation
import com.hafiz.quran.presentation.theme.HafizQuranTheme
import org.koin.android.ext.android.inject

class MainActivity : AppCompatActivity() {
    private val progressDataStore: ProgressDataStore by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by progressDataStore.themeMode.collectAsState(initial = "system")
            val isDark = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            HafizQuranTheme(darkTheme = isDark) {
                AppNavigation()
            }
        }
    }
}

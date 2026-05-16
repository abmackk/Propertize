package com.propertize.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.propertize.app.domain.repository.UserRepository
import com.propertize.app.ui.navigation.PropertizeNavigation
import com.propertize.app.ui.theme.PropertizeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Propertize)
        super.onCreate(savedInstanceState)
        setContent {
            val darkMode by userRepository.getThemeMode().collectAsState(initial = false)
            PropertizeTheme(darkTheme = darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PropertizeNavigation()
                }
            }
        }
    }
}
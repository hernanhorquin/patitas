package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.database.AppDatabase
import com.example.data.repository.AnimalRepository
import com.example.data.repository.MessageRepository
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.AppViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core Room dependency instances
        val database = AppDatabase.getDatabase(applicationContext)
        val animalRepository = AnimalRepository(database.animalDao())
        val messageRepository = MessageRepository(database.messageDao())

        // ViewModel initialization
        val viewModel: AppViewModel by viewModels {
            AppViewModelFactory(animalRepository, messageRepository)
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    MainAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}


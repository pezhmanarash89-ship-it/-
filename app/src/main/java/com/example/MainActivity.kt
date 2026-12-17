package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SakhtYarApp
import com.example.ui.SakhtYarViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0E4735"))
        )
        setContent {
            val viewModel: SakhtYarViewModel = viewModel(
                factory = SakhtYarViewModel.factory(application)
            )
            SakhtYarApp(viewModel = viewModel)
        }
    }
}

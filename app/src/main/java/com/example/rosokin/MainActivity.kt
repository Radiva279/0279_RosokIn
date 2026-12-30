package com.example.rosokin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rosokin.ui.navigation.RosokInNavGraph
import com.example.rosokin.ui.viewmodel.AuthViewModel
import com.example.rosokin.ui.viewmodel.AuthViewModelFactory
import com.example.rosokin.ui.theme.RosokInTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as RosokInApp).container

        setContent {
            RosokInTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(appContainer.authRepository)
                )
                RosokInNavGraph(
                    appContainer = appContainer,
                    authViewModel = authViewModel
                )
            }
        }
    }
}
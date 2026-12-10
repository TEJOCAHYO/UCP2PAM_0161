package com.example.peternakanku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.peternakanku.data.local.SessionManager
import com.example.peternakanku.data.remote.RetrofitClient
import com.example.peternakanku.data.repository.TernakRepository
import com.example.peternakanku.ui.navigation.AppNavigation
import com.example.peternakanku.ui.theme.PeternakankuTheme
import com.example.peternakanku.ui.viewmodel.TernakViewModel
import com.example.peternakanku.ui.viewmodel.TernakViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(applicationContext)
        val apiService = RetrofitClient.create(sessionManager)
        val repository = TernakRepository(apiService, sessionManager)
        val factory = TernakViewModelFactory(repository, sessionManager)

        setContent {
            PeternakankuTheme {
                val ternakViewModel: TernakViewModel = viewModel(factory = factory)
                AppNavigation(viewModel = ternakViewModel)
            }
        }
    }
}

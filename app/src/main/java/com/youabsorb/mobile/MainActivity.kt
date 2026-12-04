package com.youabsorb.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youabsorb.mobile.assistant.FloatingAssistantService
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.state.YouAbsorbViewModelFactory
import com.youabsorb.mobile.ui.YouAbsorbApp
import com.youabsorb.mobile.ui.theme.YouAbsorbTheme

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        FloatingAssistantService.restoreIfEnabled(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as YouAbsorbApplication).container
        setContent {
            val vm: YouAbsorbViewModel = viewModel(
                factory = YouAbsorbViewModelFactory(container::createViewModel)
            )
            YouAbsorbTheme { YouAbsorbApp(vm) }
        }
    }
}

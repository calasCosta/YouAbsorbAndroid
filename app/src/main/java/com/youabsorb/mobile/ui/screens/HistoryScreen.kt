package com.youabsorb.mobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.Destination
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.SubpageHeader
import com.youabsorb.mobile.ui.components.ScreenNote

@Composable
fun HistoryScreen(vm: YouAbsorbViewModel) {
    Column(Modifier.fillMaxSize()) {
        SubpageHeader("Video history", onBack = { vm.navigate(Destination.HOME) })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ScreenNote("Sample video history. Automatic YouTube detection is not implemented in this build.")
            vm.videos.forEach { video ->
                VideoRow(video)
            }
        }
    }
}

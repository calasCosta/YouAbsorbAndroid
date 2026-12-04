package com.youabsorb.mobile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.*
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.screens.*
import com.youabsorb.mobile.domain.transcript.TranscriptFetchResult
import com.youabsorb.mobile.assistant.YouAbsorbVoiceInteractionService
import com.youabsorb.mobile.ui.theme.*

private val mainDestinations = listOf(
    Destination.HOME, Destination.WORDS, Destination.PRACTICE, Destination.PROGRESS
)

@Composable
fun YouAbsorbApp(vm: YouAbsorbViewModel) {
    val destination = vm.destination
    BackHandler(enabled = vm.canNavigateBack || destination != Destination.HOME || vm.selectedWord != null || vm.proDialog) {
        when {
            vm.selectedWord != null -> vm.selectedWord = null
            vm.proDialog -> vm.proDialog = false
            else -> vm.navigateBack()
        }
    }
    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (destination in mainDestinations) {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    mainDestinations.forEach { item ->
                        val icon = when (item) {
                            Destination.HOME -> Icons.Default.Home
                            Destination.WORDS -> Icons.Default.MenuBook
                            Destination.PRACTICE -> Icons.Default.Style
                            else -> Icons.Default.ShowChart
                        }
                        NavigationBarItem(
                            selected = destination == item,
                            onClick = { vm.navigate(item) },
                            icon = { Icon(icon, item.label, Modifier.size(23.dp)) },
                            label = { Text(item.label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Brand, selectedTextColor = Brand,
                                indicatorColor = BrandLight, unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        }
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (destination) {
                Destination.HOME -> HomeScreen(vm)
                Destination.WORDS -> VocabularyScreen(vm)
                Destination.PRACTICE -> PracticeScreen(vm)
                Destination.PROGRESS -> ProgressScreen(vm)
                Destination.IMPORTED_TRANSCRIPT -> vm.importedTranscript?.let { document ->
                    val caption by YouAbsorbVoiceInteractionService.capturedCaption.collectAsState()
                    AssistantPanel(
                        vm = vm, modifier = Modifier.fillMaxSize().imePadding(),
                        subtitle = "Video ID: ${document.videoId}",
                        onClose = vm::navigateBack,
                        transcript = TranscriptFetchResult.Available(document),
                        canCollapse = false,
                        capturedCaption = caption?.takeIf { it.videoId == document.videoId }?.text
                    )
                }
                Destination.HISTORY -> HistoryScreen(vm)
                Destination.ACCOUNT -> AccountScreen(vm)
                Destination.ONBOARDING -> OnboardingScreen(vm)
            }
        }
    }
    vm.selectedWord?.let { word ->
        WordDetailDialog(
            word = vm.words.firstOrNull { it.id == word.id } ?: word,
            onDismiss = { vm.selectedWord = null },
            onSave = { vm.toggleSaved(word) },
            onMastery = { vm.setMastery(word, it) },
            onNotes = { vm.updateNotes(word, it) }
        )
    }
    if (vm.proDialog) {
        AlertDialog(
            onDismissRequest = { vm.proDialog = false },
            icon = { BrandLogo(48.dp) },
            title = { Text("Learn without limits", color = TextDark, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text("Unlock longer review sessions, additional AI chats and expanded analysis.", fontSize = 13.sp, color = Muted)
                    listOf("monthly" to "Monthly", "yearly" to "Yearly · best value").forEach { (key, label) ->
                        FilterChip(label = "$label · Price TBD", selected = vm.chosenPlan == key) { vm.chosenPlan = key }
                    }
                    ScreenNote("Demonstration only. Billing and subscription prices are not connected.")
                }
            },
            confirmButton = { TextButton(onClick = { vm.proDialog = false }) { Text("Close preview") } },
            containerColor = Color.White
        )
    }
}

@Composable
fun SubpageHeader(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextDark) }
        Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

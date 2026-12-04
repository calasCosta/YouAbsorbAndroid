package com.youabsorb.mobile.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.Destination
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.SubpageHeader
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*
import com.youabsorb.mobile.assistant.FloatingAssistantControls
import com.youabsorb.mobile.assistant.TranscriptValidationCard

@Composable
fun AccountScreen(vm: YouAbsorbViewModel) {
    var reviewReminder by remember { mutableStateOf(false) }
    var showSampleAlert by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        SubpageHeader("Account & settings", onBack = { vm.navigate(Destination.HOME) })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)) {
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandLogo(49.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Guest learner", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Not signed in · Local design demo", fontSize = 11.sp, color = Muted)
                    }
                }
                Spacer(Modifier.height(13.dp))
                OutlinedButton(onClick = { showSampleAlert = true }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("Continue with Google · Preview", color = Brand, fontWeight = FontWeight.Bold)
                }
            }
            Column(
                Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Brand, Color(0xFF9182F8))), RoundedCornerShape(20.dp)).padding(19.dp)
            ) {
                Text("✦ YOUABSORB PRO", color = Color.White.copy(alpha = .82f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Grow your English, without limits.", fontSize = 19.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                Button(onClick = { vm.proDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Brand)) {
                    Text("Explore Pro", fontWeight = FontWeight.Bold)
                }
            }
            SectionTitle("Learning preferences")
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Daily review reminder", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Visual preference only in this build", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = reviewReminder, onCheckedChange = { reviewReminder = it })
                }
            }
            SectionTitle("Assistant setup")
            SoftCard { FloatingAssistantControls() }
            SoftCard {
                OutlinedButton(onClick = { vm.navigate(Destination.ONBOARDING) }, shape = RoundedCornerShape(12.dp)) {
                    Text("View learning walkthrough")
                }
            }
            SectionTitle("M1 transcript research")
            SoftCard { TranscriptValidationCard(vm::openImportedTranscript) }
            SectionTitle("Privacy & data")
            SoftCard {
                Text("What this preview stores", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(7.dp))
                Text("Vocabulary and AI chat are still sample-only. Authorized VTT/SRT files chosen in the research screen are cached locally for seven days. This build does not sign in, upload transcript data, record screens, or process payments.",
                    fontSize = 12.sp, color = Muted, lineHeight = 18.sp)
                Spacer(Modifier.height(10.dp))
                Text("Production Firebase sync, account deletion and permissions will be implemented separately.", fontSize = 11.sp, color = Muted)
            }
            Text("YouAbsorb Mobile · M1 window feasibility 0.5.2", color = Muted, fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp))
        }
    }
    if (showSampleAlert) AlertDialog(onDismissRequest = { showSampleAlert = false },
        title = { Text("Design preview") },
        text = { Text("Google Sign-In is not connected in this version. No account data is transmitted.") },
        confirmButton = { TextButton(onClick = { showSampleAlert = false }) { Text("OK") } })
}

package com.youabsorb.mobile.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.*
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*

@Composable
fun HomeScreen(vm: YouAbsorbViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader("Your learning studio", "Good to see you ✦", action = {
            IconButton(onClick = { vm.navigate(Destination.ACCOUNT) }) {
                Icon(Icons.Default.AccountCircle, "Account", tint = Brand, modifier = Modifier.size(30.dp))
            }
        })
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                StatCard("Saved words", "${vm.savedWords.size}", "Across your lessons", Modifier.weight(1f))
                StatCard("Ready to review", "${vm.savedWords.count { it.mastery != Mastery.MASTERED }}", "Practice a little today", Modifier.weight(1f))
            }
            SectionTitle("Recent videos", action = "View history") { vm.navigate(Destination.HISTORY) }
            vm.videos.firstOrNull()?.let { VideoRow(it) }
            SectionTitle("Daily practice", action = "Start review") { vm.navigate(Destination.PRACTICE) }
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).background(BrandLight, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Style, null, tint = Brand)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Keep your vocabulary fresh", color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Review 5 words in a quick session", color = Muted, fontSize = 11.sp)
                    }
                    IconButton(onClick = { vm.navigate(Destination.PRACTICE) }) {
                        Icon(Icons.Default.ArrowForward, "Start practice", tint = Brand)
                    }
                }
            }
            SectionTitle("Your momentum")
            ActivityHeatmap(vm.activity)
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
fun VideoRow(video: Video) {
    Surface(color = Color.White, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Border)) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(width = 99.dp, height = 69.dp).background(
                    Brush.linearGradient(listOf(Color(0xFF304466), Color(0xFF7895B7))),
                    RoundedCornerShape(12.dp)
                ), contentAlignment = Alignment.Center
            ) { Text(video.icon, fontSize = 29.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(video.title, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(5.dp))
                Text(video.channel, fontSize = 10.sp, color = Muted)
                Spacer(Modifier.height(7.dp))
                PillLabel("${video.words} words · ${video.duration}")
            }
        }
    }
}

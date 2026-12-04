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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*

@Composable
fun PracticeScreen(vm: YouAbsorbViewModel) {
    val cards = vm.currentReviewWords
    val done = vm.reviewIndex >= cards.size && cards.isNotEmpty()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader("Remember more", "Smart flashcards")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("SESSION SIZE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.width(9.dp))
            listOf(5, 10, 15, 20).forEach { count ->
                Spacer(Modifier.width(5.dp))
                FilterChip(if (count == 5) "$count" else "$count ✦", count == vm.reviewSize) {
                    if (count > 5) vm.proDialog = true else vm.startReview(count)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (cards.isEmpty()) {
            EmptyState("No words to review", "Save vocabulary from a video lesson first.")
            return@Column
        }
        if (done) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(55.dp))
                Text("✦", fontSize = 54.sp, color = Brand)
                Spacer(Modifier.height(9.dp))
                Text("Session complete!", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(7.dp))
                Text("A little practice goes a long way.", fontSize = 13.sp, color = Muted)
                Spacer(Modifier.height(26.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Reviewed", "${cards.size}", "Sample session", Modifier.weight(1f))
                    StatCard("Marked easy", "${vm.reviewFeedback.count { it }}", "Keep it going", Modifier.weight(1f))
                }
                Spacer(Modifier.height(25.dp))
                PrimaryButton("Review again", onClick = { vm.startReview(5) }, Modifier.fillMaxWidth())
                ScreenNote("Review changes are held in memory for this demo; spaced-repetition scheduling is not connected.")
            }
        } else {
            val word = cards[vm.reviewIndex]
            Text("CARD ${vm.reviewIndex + 1} OF ${cards.size}", fontSize = 11.sp, color = Muted,
                fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), textAlign = TextAlign.Center)
            LinearProgressIndicator(progress = { vm.reviewIndex.toFloat() / cards.size }, modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 18.dp).height(6.dp),
                color = Brand, trackColor = BrandLight)
            Surface(
                onClick = { vm.reviewFlipped = !vm.reviewFlipped },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).heightIn(min = 300.dp),
                color = Color(0xFFF8F6FF), shape = RoundedCornerShape(25.dp), border = BorderStroke(1.dp, Color(0xFFDED8FF))
            ) {
                Column(Modifier.fillMaxSize().padding(25.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Text("✦", fontSize = 26.sp, color = Brand)
                    Spacer(Modifier.height(20.dp))
                    Text(if (vm.reviewFlipped) "MEANING & CONTEXT" else "DO YOU REMEMBER?", fontSize = 10.sp,
                        letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9184C9))
                    Spacer(Modifier.height(10.dp))
                    Text(if (vm.reviewFlipped) word.meaning else word.term,
                        fontSize = if (vm.reviewFlipped) 19.sp else 30.sp, lineHeight = 33.sp,
                        color = TextDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(13.dp))
                    Text(if (vm.reviewFlipped) "“${word.example}”" else "Think of the meaning before flipping.",
                        fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center, lineHeight = 18.sp)
                    Spacer(Modifier.height(24.dp))
                    Text(if (vm.reviewFlipped) "Tap to see term" else "Tap card to reveal answer", color = Brand, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            if (vm.reviewFlipped) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { vm.gradeReview(false) }, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp)) {
                        Text("Hard", color = Learning, fontWeight = FontWeight.Bold)
                    }
                    PrimaryButton("Easy ✓", { vm.gradeReview(true) }, Modifier.weight(1f))
                }
            } else {
                PrimaryButton("Reveal answer", { vm.reviewFlipped = true }, Modifier.fillMaxWidth().padding(horizontal = 22.dp))
            }
            Spacer(Modifier.height(15.dp))
            ScreenNote("Demo flashcards: the first 5 saved words. Longer sessions require Pro in the intended product.")
        }
    }
}

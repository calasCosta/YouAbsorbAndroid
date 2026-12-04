package com.youabsorb.mobile.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.Destination
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*

private data class IntroStep(val icon: String, val kicker: String, val title: String, val detail: String)
private val steps = listOf(
    IntroStep("✦", "LEARN AS YOU WATCH", "Your English companion.",
        "Meet a new way to understand videos, discover expressions and build vocabulary."),
    IntroStep("▶", "CONTEXT MATTERS", "Understand what you hear.",
        "Invoke an assistant while watching YouTube. Video recognition and transcript access are being validated separately."),
    IntroStep("✓", "MAKE IT STICK", "Keep every new word.",
        "Save expressions, practice with smart flashcards and see your progress over time.")
)

@Composable
fun OnboardingScreen(vm: YouAbsorbViewModel) {
    val step = steps[vm.onboardingStep.coerceIn(0, steps.lastIndex)]
    Column(Modifier.fillMaxSize().background(Background).padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(top = 22.dp), verticalAlignment = Alignment.CenterVertically) {
            BrandLogo(39.dp)
            Spacer(Modifier.width(11.dp))
            Text("YouAbsorb", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { vm.navigate(Destination.HOME) }) { Text("Skip") }
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(156.dp).background(
            Brush.linearGradient(listOf(Color(0xFFE1DAFF), Color(0xFFF4F1FF))), CircleShape
        ), contentAlignment = Alignment.Center) {
            Text(step.icon, fontSize = 68.sp, color = Brand)
        }
        Spacer(Modifier.height(38.dp))
        Text(step.kicker, color = Brand, fontSize = 11.sp, letterSpacing = 1.4.sp,
            fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        Text(step.title, textAlign = TextAlign.Center, color = TextDark, fontSize = 28.sp,
            lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(13.dp))
        Text(step.detail, textAlign = TextAlign.Center, color = Muted, fontSize = 14.sp, lineHeight = 22.sp)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            steps.forEachIndexed { index, _ ->
                Box(Modifier.size(width = if (vm.onboardingStep == index) 25.dp else 8.dp, height = 8.dp)
                    .background(if (vm.onboardingStep == index) Brand else Color(0xFFDDD8F9), CircleShape))
            }
        }
        Spacer(Modifier.height(23.dp))
        PrimaryButton(if (vm.onboardingStep == steps.lastIndex) "Explore YouAbsorb" else "Continue",
            onClick = {
                if (vm.onboardingStep == steps.lastIndex) vm.navigate(Destination.HOME)
                else vm.onboardingStep++
            }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
    }
}

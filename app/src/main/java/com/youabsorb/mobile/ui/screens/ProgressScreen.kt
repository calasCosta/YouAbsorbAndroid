package com.youabsorb.mobile.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.Mastery
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*

@Composable
fun ActivityHeatmap(activity: List<Int>) {
    SoftCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Activity · last 28 days", color = TextDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("Less → More", color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            activity.chunked(14).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    row.forEach { level ->
                        val color = when (level) {
                            0 -> Color(0xFFF0F1F7)
                            1 -> Color(0xFFE0DAFF)
                            2 -> Color(0xFFBDB3FB)
                            3 -> Color(0xFF9587F5)
                            else -> Brand
                        }
                        Box(Modifier.weight(1f).aspectRatio(1f).background(color, RoundedCornerShape(4.dp)))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Illustrative activity, not real review history.", fontSize = 10.sp, color = Muted)
    }
}

@Composable
fun ProgressScreen(vm: YouAbsorbViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader("Your journey", "Learning progress")
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                StatCard("Saved vocabulary", "${vm.savedWords.size}", "Words and expressions", Modifier.weight(1f))
                StatCard("Mastered", "${vm.savedWords.count { it.mastery == Mastery.MASTERED }}", "Keep reviewing", Modifier.weight(1f))
            }
            SectionTitle("Mastery breakdown")
            SoftCard {
                val total = vm.savedWords.size.coerceAtLeast(1)
                val countNew = vm.savedWords.count { it.mastery == Mastery.NEW }
                val countLearning = vm.savedWords.count { it.mastery == Mastery.LEARNING }
                val countMastered = vm.savedWords.count { it.mastery == Mastery.MASTERED }
                Row(Modifier.fillMaxWidth().height(13.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (countNew > 0) Box(Modifier.weight(countNew.toFloat()).fillMaxHeight().background(New, RoundedCornerShape(6.dp)))
                    if (countLearning > 0) Box(Modifier.weight(countLearning.toFloat()).fillMaxHeight().background(Learning, RoundedCornerShape(6.dp)))
                    if (countMastered > 0) Box(Modifier.weight(countMastered.toFloat()).fillMaxHeight().background(Mastered, RoundedCornerShape(6.dp)))
                }
                Spacer(Modifier.height(16.dp))
                listOf(Triple("New", countNew, New), Triple("Learning", countLearning, Learning), Triple("Mastered", countMastered, Mastered)).forEach { (label, value, color) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(3.dp)))
                        Spacer(Modifier.width(9.dp))
                        Text(label, fontSize = 12.sp, color = Muted, modifier = Modifier.weight(1f))
                        Text("$value", fontWeight = FontWeight.Bold, color = TextDark)
                    }
                }
            }
            SectionTitle("Practice activity")
            ActivityHeatmap(vm.activity)
            SectionTitle("Recent sessions")
            SoftCard {
                Text("Session history will appear here once connected to persistent learning data.", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.height(11.dp))
                PillLabel("Demo · 5 cards · 80% accuracy")
            }
            Spacer(Modifier.height(15.dp))
        }
    }
}

package com.youabsorb.mobile.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.*
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*

@Composable
fun VocabularyScreen(vm: YouAbsorbViewModel) {
    Column(Modifier.fillMaxSize()) {
        AppHeader("Your personal library", "Vocabulary")
        OutlinedTextField(
            value = vm.query, onValueChange = { vm.query = it },
            placeholder = { Text("Search your words", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White,
                unfocusedBorderColor = Border),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(13.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "New", "Learning", "Mastered").forEach { option ->
                FilterChip(option, vm.filter == option) { vm.filter = option }
            }
        }
        Spacer(Modifier.height(16.dp))
        val filtered = vm.savedWords.filter { word ->
            (vm.filter == "All" || word.mastery.label == vm.filter) &&
                (vm.query.isBlank() || word.term.contains(vm.query, true) || word.meaning.contains(vm.query, true))
        }
        Text("${filtered.size} saved expressions", color = Muted, fontSize = 11.sp,
            modifier = Modifier.padding(start = 23.dp, bottom = 10.dp))
        if (filtered.isEmpty()) {
            EmptyState("Nothing here yet", "Try a different filter or save a word.")
        } else {
            LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(filtered, key = { it.id }) { word ->
                    Surface(onClick = { vm.selectedWord = word }, color = Color.White,
                        shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Border)) {
                        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).background(BrandLight, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Text(word.term.take(1).uppercase(), color = Brand, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(word.term, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Text(word.meaning, fontSize = 11.sp, color = Muted, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(4.dp))
                            StatusPill(word.mastery)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordDetailDialog(
    word: Word,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onMastery: (Mastery) -> Unit,
    onNotes: (String) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White, dragHandle = {
        Box(Modifier.padding(top = 11.dp, bottom = 8.dp).size(width = 36.dp, height = 4.dp)
            .background(Border, RoundedCornerShape(4.dp)))
    }) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 35.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(word.mastery)
                Spacer(Modifier.width(9.dp))
                PillLabel(word.kind)
            }
            Spacer(Modifier.height(14.dp))
            Text(word.term, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Spacer(Modifier.height(21.dp))
            Text("DEFINITION", fontSize = 10.sp, color = Muted, letterSpacing = 1.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            SoftCard { Text(word.meaning, color = TextDark, fontSize = 14.sp, lineHeight = 21.sp) }
            Spacer(Modifier.height(17.dp))
            Text("IN CONTEXT", fontSize = 10.sp, color = Muted, letterSpacing = 1.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            SoftCard { Text("“${word.example}”", color = TextDark, fontSize = 14.sp, lineHeight = 21.sp) }
            Spacer(Modifier.height(14.dp))
            Text("Source: ${word.source}", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.height(18.dp))
            Text("MASTERY", fontSize = 10.sp, color = Muted, letterSpacing = 1.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Mastery.entries.forEach { mastery ->
                    FilterChip(mastery.label, word.mastery == mastery) { onMastery(mastery) }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = word.notes, onValueChange = onNotes,
                label = { Text("Personal notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3, shape = RoundedCornerShape(13.dp)
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(if (word.saved) "Remove from vocabulary" else "Save to vocabulary", onSave, Modifier.fillMaxWidth())
        }
    }
}

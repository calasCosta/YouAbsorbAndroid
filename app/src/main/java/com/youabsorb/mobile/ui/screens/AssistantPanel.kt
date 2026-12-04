package com.youabsorb.mobile.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.getSelectedText
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.assistant.OpenYouAbsorbAppButton
import com.youabsorb.mobile.domain.transcript.TranscriptFetchResult
import com.youabsorb.mobile.domain.transcript.TranscriptOrigin
import com.youabsorb.mobile.domain.transcript.TranscriptPlayback
import com.youabsorb.mobile.domain.transcript.currentCaptionIndex
import com.youabsorb.mobile.domain.transcript.parsePlaybackTimestamp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.util.Locale
import com.youabsorb.mobile.model.*
import com.youabsorb.mobile.state.YouAbsorbViewModel
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.ui.theme.*

@Composable
internal fun AssistantPanel(
    vm: YouAbsorbViewModel,
    modifier: Modifier,
    subtitle: String,
    onClose: (() -> Unit)? = null,
    onOpenApp: (() -> Unit)? = null,
    transcript: TranscriptFetchResult,
    canCollapse: Boolean = true,
    videoId: String? = (transcript as? TranscriptFetchResult.Available)?.document?.videoId,
    capturedCaption: String? = null,
    allowTimestampSync: Boolean = false
) {
    var selectedWord by remember(videoId) { mutableStateOf<CaptionVocabularySelection?>(null) }
    val listState = key(videoId) { rememberLazyListState() }
    LaunchedEffect(videoId) { vm.transcriptQuery = "" }
    Column(modifier.background(Color.White)) {
        HorizontalDivider(color = Brand.copy(alpha = .25f), thickness = 2.dp)
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 5.dp, top = 9.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (onOpenApp == null) {
                BrandLogo(34.dp)
                Spacer(Modifier.width(9.dp))
            } else {
                OpenYouAbsorbAppButton(onOpenApp)
            }
            Column(Modifier.weight(1f)) {
                Text("YouAbsorb Assistant", color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
            if (canCollapse) {
                IconButton(onClick = { vm.assistantExpanded = false }) {
                    Icon(Icons.Default.KeyboardArrowDown, "Collapse assistant", tint = Muted)
                }
            }
            if (onClose != null) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, "Close assistant", tint = Muted)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            AssistantTab.entries.forEach { tab ->
                val selected = vm.assistantTab == tab
                TextButton(onClick = { vm.assistantTab = tab }, modifier = Modifier.weight(1f)) {
                    Text(tab.label, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        color = if (selected) Brand else Muted)
                }
            }
        }
        HorizontalDivider(color = Border)
        when (vm.assistantTab) {
            AssistantTab.CHAT -> ChatTab(vm, Modifier.weight(1f))
            AssistantTab.TRANSCRIPT -> TranscriptTab(
                vm = vm,
                modifier = Modifier.weight(1f),
                transcript = transcript,
                videoId = videoId,
                capturedCaption = capturedCaption,
                selection = selectedWord,
                onWordSelected = { selectedWord = it },
                onDismissWord = { selectedWord = null },
                listState = listState,
                allowTimestampSync = allowTimestampSync
            )
            AssistantTab.ANALYSIS -> AnalysisTab(vm, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ChatTab(vm: YouAbsorbViewModel, modifier: Modifier) {
    Column(modifier.fillMaxWidth()) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 13.dp),
            contentPadding = PaddingValues(vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("✦  Your answers use a fixed sample transcript. Real AI is not connected.",
                    color = Brand, fontSize = 11.sp, lineHeight = 16.sp,
                    modifier = Modifier.background(BrandLight, RoundedCornerShape(10.dp)).padding(10.dp))
            }
            items(vm.messages) { message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.mine) Arrangement.End else Arrangement.Start) {
                    Text(message.text.replace("**", ""), fontSize = 12.sp, lineHeight = 18.sp,
                        color = if (message.mine) Color.White else TextDark,
                        modifier = Modifier.fillMaxWidth(.9f)
                            .background(if (message.mine) Brand else Color(0xFFF2F3FA), RoundedCornerShape(14.dp))
                            .padding(12.dp))
                }
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Break the ice?", "Summarize this video", "Give an example").forEach { q ->
                        FilterChip(q, false) { vm.sendChat(q) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 11.dp, end = 8.dp, top = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = vm.messageDraft, onValueChange = { vm.messageDraft = it },
                placeholder = { Text("Ask about this video…", fontSize = 12.sp) },
                modifier = Modifier.weight(1f), maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Border)
            )
            IconButton(onClick = { vm.sendChat(vm.messageDraft) }, enabled = vm.messageDraft.isNotBlank()) {
                Icon(Icons.Default.Send, "Send question", tint = Brand)
            }
        }
    }
}

@Composable
private fun TranscriptTab(
    vm: YouAbsorbViewModel,
    modifier: Modifier,
    transcript: TranscriptFetchResult,
    videoId: String?,
    capturedCaption: String?,
    selection: CaptionVocabularySelection?,
    onWordSelected: (CaptionVocabularySelection) -> Unit,
    onDismissWord: () -> Unit,
    listState: LazyListState,
    allowTimestampSync: Boolean
) {
    val unavailable = when (transcript) {
        is TranscriptFetchResult.Unavailable -> transcript.reason
        is TranscriptFetchResult.PermissionRequired -> transcript.reason
        else -> null
    }
    val imported = (transcript as? TranscriptFetchResult.Available)?.document
    val segments = imported?.segments.orEmpty()
    var positionMs by remember(videoId, segments) { mutableStateOf<Long?>(null) }
    var follow by remember(videoId, segments) { mutableStateOf(false) }
    var editing by remember(videoId) { mutableStateOf(false) }
    var timestamp by remember(videoId) { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val endMs = remember(segments) { segments.maxOfOrNull { it.endMs } }
    LaunchedEffect(videoId, segments, follow) {
        val anchor = positionMs ?: return@LaunchedEffect
        val end = endMs ?: return@LaunchedEffect
        if (!follow) return@LaunchedEffect
        val start = SystemClock.elapsedRealtime()
        while (true) {
            val next = (anchor + SystemClock.elapsedRealtime() - start).coerceAtMost(end)
            positionMs = next
            if (next == end) {
                follow = false
                break
            }
            delay(250)
        }
    }
    val playback = positionMs?.let { time -> videoId?.let { TranscriptPlayback(it, time) } }
    val currentIndex = currentCaptionIndex(imported?.videoId, segments, playback)
    val query = vm.transcriptQuery.trim()
    val indices = remember(segments, query, currentIndex) {
        segments.indices.filter { index ->
            val segment = segments[index]
            index == currentIndex || query.isEmpty() || segment.text.contains(query, true) ||
                formatCaptionTime(segment.startMs).contains(query)
        }
    }
    val rowIndex = currentIndex?.let(indices::indexOf) ?: -1
    val viewportHeight = listState.layoutInfo.viewportSize.height
    val centerPaddingPx = if (rowIndex > 0 && rowIndex < indices.lastIndex) viewportHeight / 2 else 0
    val centerPadding = with(LocalDensity.current) { centerPaddingPx.toDp() }
    LaunchedEffect(videoId, currentIndex, rowIndex, indices.size, viewportHeight) {
        if (rowIndex < 0 || viewportHeight == 0) return@LaunchedEffect
        val itemIndex = rowIndex + 2 // Player caption status and transcript source.
        snapshotFlow { listState.layoutInfo.beforeContentPadding }.first { it == centerPaddingPx }
        if (rowIndex == 0) {
            listState.scrollToItem(0)
            if (listState.layoutInfo.visibleItemsInfo.none { it.index == itemIndex }) {
                listState.scrollToItem(itemIndex)
            }
        } else if (rowIndex == indices.lastIndex) {
            listState.scrollToItem(itemIndex)
        } else {
            if (listState.layoutInfo.visibleItemsInfo.none { it.index == itemIndex }) {
                listState.scrollToItem(itemIndex)
            }
            val layout = snapshotFlow { listState.layoutInfo }
                .first { info ->
                    info.beforeContentPadding == centerPaddingPx && info.visibleItemsInfo.any { it.index == itemIndex }
                }
            val item = layout.visibleItemsInfo.first { it.index == itemIndex }
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
            listState.scrollBy(item.offset + item.size / 2f - center)
        }
    }
    Column(modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        if (selection != null && videoId != null) {
            CaptionVocabularyCard(vm, selection, videoId, onDismissWord)
        }
        if (unavailable == null) {
            OutlinedTextField(value = vm.transcriptQuery, onValueChange = { vm.transcriptQuery = it },
                placeholder = { Text("Search captions", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 9.dp, bottom = 7.dp))
        }
        if (allowTimestampSync && imported != null) {
            if (editing) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val entered = parsePlaybackTimestamp(timestamp)
                    val sync: () -> Unit = {
                        if (entered != null) {
                            positionMs = entered
                            editing = false
                            focusManager.clearFocus()
                        }
                    }
                    OutlinedTextField(
                        value = timestamp, onValueChange = { timestamp = it.take(13) },
                        label = { Text("YouTube time (mm:ss)") },
                        singleLine = true, modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { sync() })
                    )
                    TextButton(enabled = entered != null, onClick = sync) { Text("Sync") }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val position = positionMs
                    Text(
                        if (position == null) "Sync unavailable"
                        else "${if (follow) "Estimated" else "Manual clock"} · ${formatCaptionTime(position)}",
                        modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall
                    )
                    if (position != null && endMs != null && position < endMs) {
                        TextButton(onClick = { follow = !follow }) {
                            Text(if (follow) "Pause" else "Estimate 1×")
                        }
                    }
                    TextButton(onClick = {
                        follow = false
                        timestamp = position?.let(::formatCaptionTime).orEmpty()
                        editing = true
                    }) { Text(if (position == null) "Sync to time" else "Resync") }
                }
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(), state = listState,
            contentPadding = PaddingValues(top = centerPadding, bottom = centerPadding + 12.dp)
        ) {
            item {
                CapturedCaptionWords(capturedCaption, onWordSelected)
            }
            if (unavailable != null) {
                item { ScreenNote(unavailable) }
            } else {
                item {
                    ScreenNote(when (imported?.origin) {
                        TranscriptOrigin.USER_IMPORTED -> "Locally imported captions for ${imported.videoId}."
                        TranscriptOrigin.AUTHORIZED_PROVIDER -> "Captions for ${imported.videoId}."
                        null -> "Transcript unavailable"
                    })
                }
                if (indices.isEmpty()) item { ScreenNote("No captions match your search.") }
                items(indices, key = { it }) { index ->
                    val caption = segments[index]
                    val current = index == currentIndex
                    Row(
                        Modifier.fillMaxWidth()
                            .then(if (current) Modifier.background(BrandLight).semantics { selected = true } else Modifier)
                            .padding(vertical = 10.dp)
                    ) {
                        Text(formatCaptionTime(caption.startMs), color = Brand, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(53.dp))
                        Column(Modifier.weight(1f)) {
                            var field by remember(caption.text) { mutableStateOf(TextFieldValue(caption.text)) }
                            BasicTextField(
                                value = field, onValueChange = { field = it }, readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = TextStyle(color = TextDark, fontSize = 12.sp, lineHeight = 19.sp)
                            )
                            val term = field.getSelectedText().text.trim()
                            if (term.length in 1..120 && term.any(Char::isLetter)) {
                                TextButton(onClick = { onWordSelected(CaptionVocabularySelection(term, caption.text)) }) {
                                    Text("Look up selection")
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = Border)
                }
            }
        }
    }
}

private fun formatCaptionTime(positionMs: Long): String {
    val seconds = positionMs / 1_000
    return if (seconds >= 3600) {
        String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
    }
}

@Composable
private fun AnalysisTab(vm: YouAbsorbViewModel, modifier: Modifier) {
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Text("✦  4 expressions found in the sample video", fontSize = 11.sp, color = Brand, fontWeight = FontWeight.Bold) }
        items(vm.words.filter { it.id <= 4 }, key = { it.id }) { word ->
            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(word.term, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.weight(1f))
                    StatusPill(word.mastery)
                }
                Spacer(Modifier.height(5.dp))
                Text(word.meaning, fontSize = 11.sp, color = Muted, lineHeight = 17.sp)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(word.kind, fontSize = 10.sp, color = Muted)
                    TextButton(onClick = { vm.toggleSaved(word) }) {
                        Text(if (word.saved) "✓ Saved" else "+ Save word", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { ScreenNote("Vocabulary explanations are locally predefined sample data.") }
    }
}

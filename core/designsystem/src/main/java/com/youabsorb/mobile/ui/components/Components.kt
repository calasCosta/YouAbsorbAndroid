package com.youabsorb.mobile.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.youabsorb.mobile.model.Mastery
import com.youabsorb.mobile.ui.theme.*

val CardShape = RoundedCornerShape(20.dp)

@Composable
fun BrandLogo(size: Dp = 42.dp) {
    Box(
        Modifier.size(size).background(
            Brush.linearGradient(listOf(Brand, Color(0xFF998BFF))),
            RoundedCornerShape(size / 3)
        ), contentAlignment = Alignment.Center
    ) { Text("✦", fontSize = (size.value * 0.55f).sp, color = Color.White, fontWeight = FontWeight.Black) }
}

@Composable
fun AppHeader(
    eyebrow: String,
    title: String,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(eyebrow.uppercase(), fontSize = 10.sp, color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(3.dp))
            Text(title, fontSize = 26.sp, color = TextDark, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.65).sp)
        }
        if (action != null) action()
    }
}

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
        if (action != null) TextButton(onClick = onAction, contentPadding = PaddingValues(0.dp)) {
            Text(action, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SoftCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth()
            .border(1.dp, Border, CardShape)
            .background(Color.White, CardShape)
            .padding(17.dp),
        content = content
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.heightIn(min = 46.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Brand),
        shape = RoundedCornerShape(13.dp)
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}

@Composable
fun StatusPill(mastery: Mastery) {
    val ink = when (mastery) { Mastery.NEW -> New; Mastery.LEARNING -> Learning; Mastery.MASTERED -> Mastered }
    val bg = when (mastery) {
        Mastery.NEW -> Color(0xFFFFEEEE)
        Mastery.LEARNING -> Color(0xFFFFF3E3)
        Mastery.MASTERED -> Color(0xFFE5F7EE)
    }
    Text(
        mastery.label, color = ink, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(bg, RoundedCornerShape(7.dp)).padding(horizontal = 9.dp, vertical = 5.dp)
    )
}

@Composable
fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) Brand else Color.White,
        shape = CircleShape,
        border = if (selected) null else BorderStroke(1.dp, Border)
    ) {
        Text(
            label, color = if (selected) Color.White else Muted,
            fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
        )
    }
}

@Composable
fun PillLabel(label: String, bg: Color = BrandLight, fg: Color = Brand) {
    Text(label, fontSize = 10.sp, color = fg, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(bg, RoundedCornerShape(7.dp)).padding(horizontal = 9.dp, vertical = 5.dp))
}

@Composable
fun StatCard(title: String, value: String, detail: String, modifier: Modifier = Modifier) {
    SoftCard(modifier) {
        Text(title, fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        Spacer(Modifier.height(3.dp))
        Text(detail, fontSize = 10.sp, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ScreenNote(text: String) {
    Text(text, color = Muted, fontSize = 11.sp, lineHeight = 16.sp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 8.dp))
}

@Composable
fun EmptyState(title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 35.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✧", fontSize = 32.sp, color = Brand)
        Spacer(Modifier.height(9.dp))
        Text(title, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.height(5.dp))
        Text(description, fontSize = 12.sp, color = Muted)
    }
}

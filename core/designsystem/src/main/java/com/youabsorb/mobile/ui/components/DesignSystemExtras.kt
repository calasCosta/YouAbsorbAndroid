package com.youabsorb.mobile.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.youabsorb.mobile.ui.theme.Muted
import com.youabsorb.mobile.ui.theme.TextDark

@Composable
fun LoadingState(label: String = "Loading…", modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        Text(label, color = TextDark)
    }
}

@Composable
fun ErrorState(title: String, description: String, retry: (() -> Unit)? = null) {
    SoftCard {
        Text(title, color = TextDark, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(description, color = Muted)
        if (retry != null) {
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = retry) { Text("Retry") }
        }
    }
}

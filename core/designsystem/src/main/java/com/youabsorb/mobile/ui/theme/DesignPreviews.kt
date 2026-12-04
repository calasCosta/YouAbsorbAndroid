package com.youabsorb.mobile.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.youabsorb.mobile.ui.components.*
import com.youabsorb.mobile.model.Mastery

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ComponentsPreview() {
    YouAbsorbTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AppHeader("Your learning hub", "Welcome back")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(Mastery.NEW)
                StatusPill(Mastery.LEARNING)
                StatusPill(Mastery.MASTERED)
            }
            StatCard("Saved words", "128", "Your vocabulary")
            PrimaryButton("Start practicing", {})
        }
    }
}

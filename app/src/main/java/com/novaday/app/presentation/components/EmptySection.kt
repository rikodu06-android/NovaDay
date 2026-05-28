package com.novaday.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novaday.app.presentation.theme.NovaWhiteAlpha60

@Composable
fun EmptySection(
    emoji: String,
    title: String,
    subtitle: String
) {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        Text(
            text       = title,
            style      = MaterialTheme.typography.titleMedium,
            color      = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text  = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = NovaWhiteAlpha60
        )
    }
}
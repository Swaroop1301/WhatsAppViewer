package com.swaroop.whatsappviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.swaroop.whatsappviewer.ui.theme.DateChipBg
import com.swaroop.whatsappviewer.ui.theme.DateChipText

/**
 * Centered date separator chip — rendered between messages from different dates.
 * Matches WhatsApp's rounded pill-shaped date header style.
 */
@Composable
fun DateHeader(
    date: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date,
            style = MaterialTheme.typography.bodyMedium,
            color = DateChipText,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(DateChipBg)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

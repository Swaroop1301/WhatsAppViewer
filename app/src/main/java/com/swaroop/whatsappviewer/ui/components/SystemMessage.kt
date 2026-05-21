package com.swaroop.whatsappviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.swaroop.whatsappviewer.ui.theme.SystemMsgBg
import com.swaroop.whatsappviewer.ui.theme.SystemMsgText

/**
 * Centered system message chip for notifications like
 * "Messages and calls are end-to-end encrypted" or "X added Y".
 */
@Composable
fun SystemMessage(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = SystemMsgText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(max = 340.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SystemMsgBg)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

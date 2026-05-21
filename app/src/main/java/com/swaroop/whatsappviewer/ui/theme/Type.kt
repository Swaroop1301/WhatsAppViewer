package com.swaroop.whatsappviewer.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val WhatsAppTypography = Typography(
    // Message body text
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary,
        lineHeight = 20.sp
    ),
    // Sender name in group chats
    labelLarge = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 18.sp
    ),
    // Timestamp inside bubble
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary,
        lineHeight = 14.sp
    ),
    // System message text
    bodySmall = TextStyle(
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Normal,
        color = SystemMsgText,
        lineHeight = 16.sp
    ),
    // Date header chip
    bodyMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = DateChipText,
        lineHeight = 16.sp
    ),
    // Top bar title
    titleMedium = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary,
        lineHeight = 24.sp
    ),
    // Top bar subtitle (participant count, etc.)
    titleSmall = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary,
        lineHeight = 18.sp
    )
)

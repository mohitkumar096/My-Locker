package com.mohit.mylocker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    // Small components: chips, small buttons, text fields
    small = RoundedCornerShape(8.dp),
    // Medium components: cards, dialogs, bottom sheets
    medium = RoundedCornerShape(12.dp),
    // Large components: modals, navigation drawers
    large = RoundedCornerShape(16.dp),
    // Extra large: bottom sheets, full dialogs
    extraLarge = RoundedCornerShape(24.dp)
)
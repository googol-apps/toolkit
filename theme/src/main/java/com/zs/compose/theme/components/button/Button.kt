package com.zs.compose.theme.components.button

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

object Button {
    // ── Size & spacing (flip with orientation) ──────────────────────────────
    val MinSize = DpSize(40.dp, 40.dp)

    // Gap between icon and label. Stacked layouts usually want a tighter gap.
    val HorizontalIconSpacing = 8.dp
    val VerticalIconSpacing = 4.dp

    // ── Elevation per state ─────────────────────────────────────────────────
    val DefaultElevation = 0.dp
    val HoveredElevation = 3.dp
    val FocusedElevation = 4.dp
    val PressedElevation = 6.dp
    val DisabledElevation = 0.dp

    // ── Disabled ────────────────────────────────────────────────────────────
    private const val DisabledContainerAlpha = 0.12f
    private const val DisabledContentAlpha = 0.38f

    private const val PressedScale = 1.1f         // optional press feedback
    private const val FocussedScale = 1.05f
    private const val HoveredScale = 1.05f



}
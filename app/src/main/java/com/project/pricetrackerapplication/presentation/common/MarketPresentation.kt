package com.project.pricetrackerapplication.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection

private val PriceUpColor = Color(0xFF2E7D32)
private val PriceDownColor = Color(0xFFC62828)

@Composable
fun directionColor(direction: PriceDirection): Color = when (direction) {
    PriceDirection.UP -> PriceUpColor
    PriceDirection.DOWN -> PriceDownColor
    PriceDirection.UNCHANGED -> MaterialTheme.colorScheme.onSurfaceVariant
}

fun directionArrow(direction: PriceDirection): String = when (direction) {
    PriceDirection.UP -> "↑"
    PriceDirection.DOWN -> "↓"
    PriceDirection.UNCHANGED -> "→"
}

@Composable
fun PriceWithDirection(
    currentPrice: String,
    direction: PriceDirection,
    priceTextStyle: TextStyle = MaterialTheme.typography.titleMedium,
    arrowTextStyle: TextStyle = MaterialTheme.typography.titleLarge
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = currentPrice,
            style = priceTextStyle
        )
        Text(
            text = directionArrow(direction),
            style = arrowTextStyle,
            color = directionColor(direction),
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun ConnectionStatusIndicator(
    connectionStatus: ConnectionStatus,
    labelStyle: TextStyle = MaterialTheme.typography.titleMedium
) {
    val (indicatorColor, label) = when (connectionStatus) {
        ConnectionStatus.Connected -> MaterialTheme.colorScheme.primary to "Connected"
        ConnectionStatus.Disconnected -> MaterialTheme.colorScheme.error to "Disconnected"
        ConnectionStatus.Connecting -> MaterialTheme.colorScheme.secondary to "Connecting"
        ConnectionStatus.Reconnecting -> MaterialTheme.colorScheme.tertiary to "Reconnecting"
        ConnectionStatus.Idle -> MaterialTheme.colorScheme.onSurfaceVariant to "Idle"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "●",
            color = indicatorColor,
            style = labelStyle
        )
        Text(
            text = label,
            style = labelStyle
        )
    }
}

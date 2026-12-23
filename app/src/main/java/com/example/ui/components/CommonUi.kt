package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GeometryDiagramType
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.StatusGapBg
import com.example.ui.theme.StatusGapBorder
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.SurfaceWhite

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color = BorderHairline,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.5.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(EmeraldContainer, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AiLoadingCard(
    message: String,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier,
        containerColor = EmeraldContainer.copy(alpha = 0.45f),
        borderColor = EmeraldPrimary.copy(alpha = 0.35f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = EmeraldPrimary
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun FriendlyErrorCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier,
        containerColor = StatusGapBg,
        borderColor = StatusGapBorder
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Lỗi",
                tint = StatusGapRed,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusGapRed
                )
                if (onRetry != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRetry,
                        border = BorderStroke(1.dp, StatusGapRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusGapRed)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Thử lại")
                    }
                }
            }
        }
    }
}

@Composable
fun GeometryDiagramCard(
    diagramType: GeometryDiagramType,
    caption: String,
    modifier: Modifier = Modifier
) {
    if (diagramType == GeometryDiagramType.NONE) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceVariantLight,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val w = size.width
                val h = size.height
                val strokeColor = InkPrimary
                val gardenColor = Color(0xFFBBF7D0)
                val walkwayColor = Color(0xFFE2E8F0)
                val accentColor = EmeraldPrimary

                when (diagramType) {
                    GeometryDiagramType.RECTANGLE_WALKWAY, GeometryDiagramType.TILED_COURTYARD -> {
                        val rectW = w * 0.72f
                        val rectH = h * 0.68f
                        val left = (w - rectW) / 2f
                        val top = (h - rectH) / 2f
                        drawRect(color = gardenColor, topLeft = Offset(left, top), size = Size(rectW, rectH))
                        val walkW = rectW * 0.14f
                        val walkLeft = left + (rectW - walkW) / 2f
                        drawRect(color = walkwayColor, topLeft = Offset(walkLeft, top), size = Size(walkW, rectH))
                        drawRect(color = strokeColor, topLeft = Offset(left, top), size = Size(rectW, rectH), style = Stroke(2.5f))
                        drawRect(color = strokeColor, topLeft = Offset(walkLeft, top), size = Size(walkW, rectH), style = Stroke(2.5f))
                    }
                    GeometryDiagramType.TRAPEZOID_GARDEN -> {
                        val topW = w * 0.42f
                        val botW = w * 0.76f
                        val trapH = h * 0.68f
                        val topY = (h - trapH) / 2f
                        val botY = topY + trapH
                        val cx = w / 2f
                        val path = Path().apply {
                            moveTo(cx - topW / 2f, topY)
                            lineTo(cx + topW / 2f, topY)
                            lineTo(cx + botW / 2f, botY)
                            lineTo(cx - botW / 2f, botY)
                            close()
                        }
                        drawPath(path, color = gardenColor)
                        drawPath(path, color = strokeColor, style = Stroke(2.5f))
                        // Altitude dashed line
                        drawLine(
                            color = accentColor,
                            start = Offset(cx - topW / 2f, topY),
                            end = Offset(cx - topW / 2f, botY),
                            strokeWidth = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                        // Center square pond
                        val pondSize = trapH * 0.42f
                        drawRect(
                            color = Color(0xFFBAE6FD),
                            topLeft = Offset(cx - pondSize / 2f, topY + (trapH - pondSize) / 2f),
                            size = Size(pondSize, pondSize)
                        )
                        drawRect(
                            color = strokeColor,
                            topLeft = Offset(cx - pondSize / 2f, topY + (trapH - pondSize) / 2f),
                            size = Size(pondSize, pondSize),
                            style = Stroke(2.2f)
                        )
                    }
                    GeometryDiagramType.SEGMENT_MIDPOINT -> {
                        val cy = h * 0.55f
                        val startX = w * 0.1f
                        val endX = w * 0.9f
                        drawLine(strokeColor, Offset(startX, cy), Offset(endX, cy), strokeWidth = 3f)
                        // Arrow tip at right end (ray Ox)
                        drawLine(strokeColor, Offset(endX - 12f, cy - 8f), Offset(endX, cy), strokeWidth = 3f)
                        drawLine(strokeColor, Offset(endX - 12f, cy + 8f), Offset(endX, cy), strokeWidth = 3f)
                        val pts = listOf(0.14f, 0.40f, 0.60f, 0.80f)
                        pts.forEachIndexed { i, frac ->
                            val px = w * frac
                            drawCircle(
                                color = if (i == 2) Color(0xFFD97706) else accentColor,
                                radius = 7f,
                                center = Offset(px, cy)
                            )
                        }
                        // Tick marks on AM and MB
                        drawLine(accentColor, Offset(w * 0.50f, cy - 8f), Offset(w * 0.50f, cy + 8f), 2.5f)
                        drawLine(accentColor, Offset(w * 0.70f, cy - 8f), Offset(w * 0.70f, cy + 8f), 2.5f)
                    }
                    GeometryDiagramType.NONE -> Unit
                }
            }
            if (caption.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

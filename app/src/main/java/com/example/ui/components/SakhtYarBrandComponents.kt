package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Foundation
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.ToolType
import com.example.localization.LocalStrings
import com.example.ui.theme.AreaAccent
import com.example.ui.theme.ConcreteAccent
import com.example.ui.theme.CostAccent
import com.example.ui.theme.FlooringAccent
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.PaintAccent
import com.example.ui.theme.TileAccent
import com.example.ui.theme.WarmGold

@Composable
fun SakhtYarLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    houseColor: Color = Color.White,
    rulerColor: Color = WarmGold
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.075f

        // House outline
        val housePath = Path().apply {
            moveTo(w * 0.14f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.48f)
            lineTo(w * 0.76f, h * 0.48f)
            lineTo(w * 0.76f, h * 0.80f)
            lineTo(w * 0.50f, h * 0.80f)
            moveTo(w * 0.24f, h * 0.48f)
            lineTo(w * 0.24f, h * 0.80f)
            lineTo(w * 0.47f, h * 0.80f)
        }
        drawPath(
            path = housePath,
            color = houseColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Four small window squares
        val winSize = w * 0.085f
        val gap = w * 0.032f
        val winLeft = w * 0.50f - winSize - gap / 2f
        val winTop = h * 0.44f
        drawRect(houseColor, Offset(winLeft, winTop), Size(winSize, winSize))
        drawRect(houseColor, Offset(winLeft + winSize + gap, winTop), Size(winSize, winSize))
        drawRect(houseColor, Offset(winLeft, winTop + winSize + gap), Size(winSize, winSize))
        drawRect(houseColor, Offset(winLeft + winSize + gap, winTop + winSize + gap), Size(winSize, winSize))

        // Angled gold construction ruler
        rotate(degrees = -45f, pivot = Offset(w * 0.67f, h * 0.67f)) {
            val rulerLeft = w * 0.40f
            val rulerTop = h * 0.59f
            val rulerW = w * 0.54f
            val rulerH = h * 0.16f
            drawRoundRect(
                color = rulerColor,
                topLeft = Offset(rulerLeft, rulerTop),
                size = Size(rulerW, rulerH),
                cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
            )
            // Ruler tick marks
            val tickColor = ForestGreen
            for (i in 1..4) {
                val tx = rulerLeft + (rulerW * i / 5f)
                drawLine(
                    color = tickColor,
                    start = Offset(tx, rulerTop),
                    end = Offset(tx, rulerTop + rulerH * 0.45f),
                    strokeWidth = w * 0.025f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun SakhtYarTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val strings = LocalStrings.current
    Surface(
        color = ForestGreen,
        contentColor = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.back,
                        tint = Color.White
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                actions()
                if (onBackClick == null) {
                    // Maintain balanced spacing if no trailing actions
                }
            }
        }
    }
}

@Composable
fun ToolIllustration(
    toolType: ToolType,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(toolAccentColor(toolType).copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            when (toolType) {
                ToolType.TILE -> {
                    // Layered isometric-feel ceramic tiles
                    drawRoundRect(
                        color = Color(0xFFD5B98B),
                        topLeft = Offset(w * 0.16f, h * 0.50f),
                        size = Size(w * 0.68f, h * 0.34f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = TileAccent,
                        topLeft = Offset(w * 0.12f, h * 0.24f),
                        size = Size(w * 0.76f, h * 0.42f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Tile cross grout lines
                    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.66f), strokeWidth = 3f)
                    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.12f, h * 0.45f), Offset(w * 0.88f, h * 0.45f), strokeWidth = 3f)
                }
                ToolType.PAINT -> {
                    // Paint roller
                    drawRoundRect(
                        color = PaintAccent,
                        topLeft = Offset(w * 0.16f, h * 0.14f),
                        size = Size(w * 0.58f, h * 0.24f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    val framePath = Path().apply {
                        moveTo(w * 0.74f, h * 0.26f)
                        lineTo(w * 0.86f, h * 0.26f)
                        lineTo(w * 0.86f, h * 0.48f)
                        lineTo(w * 0.46f, h * 0.48f)
                        lineTo(w * 0.46f, h * 0.62f)
                    }
                    drawPath(framePath, Color(0xFF455A64), style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawRoundRect(
                        color = Color(0xFF263238),
                        topLeft = Offset(w * 0.39f, h * 0.60f),
                        size = Size(w * 0.14f, h * 0.30f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
                ToolType.CONCRETE -> {
                    // 3D Concrete block
                    val topFace = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.86f, h * 0.28f)
                        lineTo(w * 0.50f, h * 0.44f)
                        lineTo(w * 0.14f, h * 0.28f)
                        close()
                    }
                    val leftFace = Path().apply {
                        moveTo(w * 0.14f, h * 0.28f)
                        lineTo(w * 0.50f, h * 0.44f)
                        lineTo(w * 0.50f, h * 0.86f)
                        lineTo(w * 0.14f, h * 0.68f)
                        close()
                    }
                    val rightFace = Path().apply {
                        moveTo(w * 0.50f, h * 0.44f)
                        lineTo(w * 0.86f, h * 0.28f)
                        lineTo(w * 0.86f, h * 0.68f)
                        lineTo(w * 0.50f, h * 0.86f)
                        close()
                    }
                    drawPath(topFace, Color(0xFFB0BEC5))
                    drawPath(leftFace, Color(0xFF90A4AE))
                    drawPath(rightFace, ConcreteAccent)
                    drawCircle(Color(0xFF455A64), radius = w * 0.03f, center = Offset(w * 0.30f, h * 0.55f))
                    drawCircle(Color(0xFF455A64), radius = w * 0.025f, center = Offset(w * 0.68f, h * 0.52f))
                }
                ToolType.FLOORING -> {
                    // Stacked wooden parquet planks
                    for (i in 0..2) {
                        val y = h * (0.20f + i * 0.22f)
                        drawRoundRect(
                            color = if (i % 2 == 0) FlooringAccent else Color(0xFFD99552),
                            topLeft = Offset(w * 0.12f, y),
                            size = Size(w * 0.76f, h * 0.16f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawLine(
                            color = Color(0xFF7D4918).copy(alpha = 0.5f),
                            start = Offset(w * (0.35f + i * 0.15f), y),
                            end = Offset(w * (0.35f + i * 0.15f), y + h * 0.16f),
                            strokeWidth = 2.5f
                        )
                    }
                }
                ToolType.AREA -> {
                    // Gold set-square triangle ruler
                    val outerTri = Path().apply {
                        moveTo(w * 0.16f, h * 0.84f)
                        lineTo(w * 0.84f, h * 0.84f)
                        lineTo(w * 0.16f, h * 0.16f)
                        close()
                    }
                    drawPath(outerTri, AreaAccent)
                    val innerTri = Path().apply {
                        moveTo(w * 0.32f, h * 0.68f)
                        lineTo(w * 0.56f, h * 0.68f)
                        lineTo(w * 0.32f, h * 0.44f)
                        close()
                    }
                    drawPath(innerTri, Color.White)
                    for (i in 1..5) {
                        val y = h * (0.24f + i * 0.095f)
                        drawLine(Color(0xFF5D4007), Offset(w * 0.16f, y), Offset(w * 0.24f, y), strokeWidth = 2.5f)
                    }
                }
                ToolType.COST -> {
                    // Blue calculator pad
                    drawRoundRect(
                        color = CostAccent,
                        topLeft = Offset(w * 0.20f, h * 0.12f),
                        size = Size(w * 0.60f, h * 0.76f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color(0xFFDBEAFE),
                        topLeft = Offset(w * 0.28f, h * 0.20f),
                        size = Size(w * 0.44f, h * 0.16f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    for (row in 0..2) {
                        for (col in 0..2) {
                            drawRoundRect(
                                color = if (row == 2 && col == 2) WarmGold else Color.White.copy(alpha = 0.9f),
                                topLeft = Offset(w * (0.28f + col * 0.16f), h * (0.44f + row * 0.13f)),
                                size = Size(w * 0.11f, h * 0.09f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
        val overlayVector = specialtyToolVector(toolType)
        if (overlayVector != null) {
            Icon(
                imageVector = overlayVector,
                contentDescription = null,
                tint = toolAccentColor(toolType),
                modifier = Modifier.size(size * 0.54f)
            )
        }
    }
}

private fun specialtyToolVector(toolType: ToolType): ImageVector? = when (toolType) {
    ToolType.BUILT_UP_AREA -> Icons.Filled.SquareFoot
    ToolType.FLOOR_COUNT -> Icons.Filled.Layers
    ToolType.BUILDING_MATERIALS -> Icons.Filled.Inventory2
    ToolType.QUICK_ESTIMATE -> Icons.Filled.Bolt
    ToolType.DETAILED_ESTIMATE -> Icons.Filled.Assessment
    ToolType.FOUNDATION -> Icons.Filled.Foundation
    ToolType.CONCRETE_STRUCTURE -> Icons.Filled.Domain
    ToolType.STEEL_STRUCTURE -> Icons.Filled.Hardware
    ToolType.BRICK_BLOCK -> Icons.Filled.GridView
    ToolType.PLASTER_CEMENT -> Icons.Filled.Grain
    ToolType.PLASTERING_WHITEWASH -> Icons.Filled.FormatPaint
    ToolType.MORTAR_SAND -> Icons.Filled.Terrain
    ToolType.FACADE_STONE -> Icons.Filled.Apartment
    ToolType.WATERPROOFING_ISOGAM -> Icons.Filled.WaterDrop
    ToolType.PIPES_FITTINGS -> Icons.Filled.Plumbing
    ToolType.ELECTRICAL_WIRING -> Icons.Filled.ElectricalServices
    ToolType.DOORS_WINDOWS -> Icons.Filled.DoorFront
    ToolType.ROOF_CEILING -> Icons.Filled.Roofing
    ToolType.STAIRS -> Icons.Filled.Stairs
    ToolType.WALL_PARTITIONING -> Icons.Filled.ViewWeek
    ToolType.LABOR_WAGE -> Icons.Filled.Engineering
    ToolType.TRANSPORT_MACHINERY -> Icons.Filled.LocalShipping
    ToolType.MATERIAL_WASTE -> Icons.Filled.Recycling
    ToolType.PERMITS_OVERHEAD -> Icons.Filled.Description
    ToolType.CONTINGENCY_RISK -> Icons.Filled.Shield
    else -> null
}

fun toolAccentColor(toolType: ToolType): Color = when (toolType) {
    ToolType.TILE -> TileAccent
    ToolType.PAINT -> PaintAccent
    ToolType.CONCRETE -> ConcreteAccent
    ToolType.FLOORING -> FlooringAccent
    ToolType.AREA -> AreaAccent
    ToolType.COST -> CostAccent
    ToolType.BUILT_UP_AREA, ToolType.FLOOR_COUNT -> AreaAccent
    ToolType.QUICK_ESTIMATE, ToolType.DETAILED_ESTIMATE -> ForestGreen
    ToolType.FOUNDATION, ToolType.CONCRETE_STRUCTURE, ToolType.ROOF_CEILING, ToolType.STAIRS -> ConcreteAccent
    ToolType.STEEL_STRUCTURE -> Color(0xFF334155)
    ToolType.BUILDING_MATERIALS, ToolType.BRICK_BLOCK, ToolType.PLASTER_CEMENT, ToolType.MORTAR_SAND -> Color(0xFFB45309)
    ToolType.PLASTERING_WHITEWASH, ToolType.WALL_PARTITIONING -> PaintAccent
    ToolType.FACADE_STONE -> FlooringAccent
    ToolType.WATERPROOFING_ISOGAM, ToolType.PIPES_FITTINGS -> TileAccent
    ToolType.ELECTRICAL_WIRING -> Color(0xFFD97706)
    ToolType.DOORS_WINDOWS -> Color(0xFF0F766E)
    ToolType.LABOR_WAGE, ToolType.TRANSPORT_MACHINERY, ToolType.MATERIAL_WASTE,
    ToolType.PERMITS_OVERHEAD, ToolType.CONTINGENCY_RISK -> CostAccent
}

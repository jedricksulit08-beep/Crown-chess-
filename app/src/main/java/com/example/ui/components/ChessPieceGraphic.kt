package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.PieceSkin

@Composable
fun ChessPieceGraphic(
    piece: ChessPiece,
    skin: PieceSkin = PieceSkin.ROYAL_IVORY,
    modifier: Modifier = Modifier.size(36.dp)
) {
    Canvas(modifier = modifier) {
        val fill = if (piece.color == PieceColor.WHITE) skin.whiteFill else skin.blackFill
        val stroke = if (piece.color == PieceColor.WHITE) skin.whiteStroke else skin.blackStroke
        val highlight = if (piece.color == PieceColor.WHITE) {
            Color.White.copy(alpha = 0.65f)
        } else {
            Color.White.copy(alpha = 0.22f)
        }
        drawChessPiece(piece.type, fill, stroke, highlight)
    }
}

fun DrawScope.drawChessPiece(
    type: PieceType,
    fill: Color,
    stroke: Color,
    highlight: Color
) {
    val w = size.width
    val h = size.height
    val strokeWidth = (w * 0.06f).coerceAtLeast(1.5f)
    val outline = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Subtle ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.25f),
        topLeft = Offset(w * 0.16f, h * 0.84f),
        size = Size(w * 0.68f, h * 0.12f)
    )

    when (type) {
        PieceType.PAWN -> {
            // Base
            drawRoundRect(
                color = fill,
                topLeft = Offset(w * 0.22f, h * 0.72f),
                size = Size(w * 0.56f, h * 0.16f),
                cornerRadius = CornerRadius(w * 0.08f)
            )
            drawRoundRect(
                color = stroke,
                topLeft = Offset(w * 0.22f, h * 0.72f),
                size = Size(w * 0.56f, h * 0.16f),
                cornerRadius = CornerRadius(w * 0.08f),
                style = outline
            )
            // Body
            val body = Path().apply {
                moveTo(w * 0.31f, h * 0.72f)
                quadraticTo(w * 0.42f, h * 0.50f, w * 0.40f, h * 0.42f)
                lineTo(w * 0.60f, h * 0.42f)
                quadraticTo(w * 0.58f, h * 0.50f, w * 0.69f, h * 0.72f)
                close()
            }
            drawPath(body, fill, style = Fill)
            drawPath(body, stroke, style = outline)
            // Collar
            drawRoundRect(
                color = fill,
                topLeft = Offset(w * 0.34f, h * 0.38f),
                size = Size(w * 0.32f, h * 0.08f),
                cornerRadius = CornerRadius(w * 0.04f)
            )
            drawRoundRect(
                color = stroke,
                topLeft = Offset(w * 0.34f, h * 0.38f),
                size = Size(w * 0.32f, h * 0.08f),
                cornerRadius = CornerRadius(w * 0.04f),
                style = outline
            )
            // Head
            drawCircle(color = fill, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.26f))
            drawCircle(color = stroke, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.26f), style = outline)
            drawCircle(color = highlight, radius = w * 0.05f, center = Offset(w * 0.44f, h * 0.21f))
        }

        PieceType.ROOK -> {
            val path = Path().apply {
                moveTo(w * 0.20f, h * 0.85f)
                lineTo(w * 0.80f, h * 0.85f)
                lineTo(w * 0.76f, h * 0.73f)
                lineTo(w * 0.68f, h * 0.68f)
                lineTo(w * 0.66f, h * 0.35f)
                lineTo(w * 0.74f, h * 0.29f)
                lineTo(w * 0.74f, h * 0.14f)
                lineTo(w * 0.63f, h * 0.14f)
                lineTo(w * 0.63f, h * 0.22f)
                lineTo(w * 0.55f, h * 0.22f)
                lineTo(w * 0.55f, h * 0.14f)
                lineTo(w * 0.45f, h * 0.14f)
                lineTo(w * 0.45f, h * 0.22f)
                lineTo(w * 0.37f, h * 0.22f)
                lineTo(w * 0.37f, h * 0.14f)
                lineTo(w * 0.26f, h * 0.14f)
                lineTo(w * 0.26f, h * 0.29f)
                lineTo(w * 0.34f, h * 0.35f)
                lineTo(w * 0.32f, h * 0.68f)
                lineTo(w * 0.24f, h * 0.73f)
                close()
            }
            drawPath(path, fill, style = Fill)
            drawPath(path, stroke, style = outline)
            drawLine(
                color = stroke,
                start = Offset(w * 0.32f, h * 0.35f),
                end = Offset(w * 0.68f, h * 0.35f),
                strokeWidth = strokeWidth
            )
        }

        PieceType.KNIGHT -> {
            val path = Path().apply {
                moveTo(w * 0.22f, h * 0.85f)
                lineTo(w * 0.78f, h * 0.85f)
                lineTo(w * 0.74f, h * 0.72f)
                quadraticTo(w * 0.74f, h * 0.42f, w * 0.60f, h * 0.20f)
                lineTo(w * 0.54f, h * 0.12f)
                lineTo(w * 0.48f, h * 0.20f)
                lineTo(w * 0.24f, h * 0.34f)
                lineTo(w * 0.27f, h * 0.45f)
                lineTo(w * 0.44f, h * 0.41f)
                quadraticTo(w * 0.45f, h * 0.55f, w * 0.28f, h * 0.72f)
                close()
            }
            drawPath(path, fill, style = Fill)
            drawPath(path, stroke, style = outline)
            drawCircle(color = stroke, radius = w * 0.04f, center = Offset(w * 0.39f, h * 0.29f))
        }

        PieceType.BISHOP -> {
            val body = Path().apply {
                moveTo(w * 0.22f, h * 0.85f)
                lineTo(w * 0.78f, h * 0.85f)
                lineTo(w * 0.72f, h * 0.73f)
                quadraticTo(w * 0.66f, h * 0.46f, w * 0.64f, h * 0.36f)
                quadraticTo(w * 0.62f, h * 0.21f, w * 0.50f, h * 0.16f)
                quadraticTo(w * 0.38f, h * 0.21f, w * 0.36f, h * 0.36f)
                quadraticTo(w * 0.34f, h * 0.46f, w * 0.28f, h * 0.73f)
                close()
            }
            drawPath(body, fill, style = Fill)
            drawPath(body, stroke, style = outline)
            drawCircle(color = fill, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.11f))
            drawCircle(color = stroke, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.11f), style = outline)
            drawLine(
                color = stroke,
                start = Offset(w * 0.43f, h * 0.29f),
                end = Offset(w * 0.57f, h * 0.41f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        PieceType.QUEEN -> {
            val body = Path().apply {
                moveTo(w * 0.20f, h * 0.85f)
                lineTo(w * 0.80f, h * 0.85f)
                lineTo(w * 0.74f, h * 0.71f)
                lineTo(w * 0.84f, h * 0.28f)
                lineTo(w * 0.67f, h * 0.46f)
                lineTo(w * 0.61f, h * 0.21f)
                lineTo(w * 0.50f, h * 0.43f)
                lineTo(w * 0.39f, h * 0.21f)
                lineTo(w * 0.33f, h * 0.46f)
                lineTo(w * 0.16f, h * 0.28f)
                lineTo(w * 0.26f, h * 0.71f)
                close()
            }
            drawPath(body, fill, style = Fill)
            drawPath(body, stroke, style = outline)
            val jewels = listOf(0.16f to 0.25f, 0.39f to 0.18f, 0.61f to 0.18f, 0.84f to 0.25f)
            for ((jx, jy) in jewels) {
                drawCircle(color = fill, radius = w * 0.045f, center = Offset(w * jx, h * jy))
                drawCircle(color = stroke, radius = w * 0.045f, center = Offset(w * jx, h * jy), style = outline)
            }
        }

        PieceType.KING -> {
            // Crown cross at top
            drawLine(
                color = stroke,
                start = Offset(w * 0.50f, h * 0.07f),
                end = Offset(w * 0.50f, h * 0.24f),
                strokeWidth = strokeWidth * 1.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = stroke,
                start = Offset(w * 0.41f, h * 0.14f),
                end = Offset(w * 0.59f, h * 0.14f),
                strokeWidth = strokeWidth * 1.4f,
                cap = StrokeCap.Round
            )
            val body = Path().apply {
                moveTo(w * 0.20f, h * 0.86f)
                lineTo(w * 0.80f, h * 0.86f)
                lineTo(w * 0.74f, h * 0.72f)
                quadraticTo(w * 0.82f, h * 0.40f, w * 0.65f, h * 0.28f)
                lineTo(w * 0.50f, h * 0.25f)
                lineTo(w * 0.35f, h * 0.28f)
                quadraticTo(w * 0.18f, h * 0.40f, w * 0.26f, h * 0.72f)
                close()
            }
            drawPath(body, fill, style = Fill)
            drawPath(body, stroke, style = outline)
            // Crown gold band
            drawRoundRect(
                color = stroke,
                topLeft = Offset(w * 0.29f, h * 0.62f),
                size = Size(w * 0.42f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
            drawCircle(color = highlight, radius = w * 0.06f, center = Offset(w * 0.45f, h * 0.42f))
        }
    }
}

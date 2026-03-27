package com.jesusrodriguez.combatorganizer.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object CombatBracketIcons {

    val ArrowBack: ImageVector by lazy {
        ImageVector.Builder(
            name = "ArrowBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
            }
        }.build()
    }

    val Sports: ImageVector by lazy {
        ImageVector.Builder(
            name = "Sports",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 5f)
                lineTo(19f, 19f)
                moveTo(5f, 5f)
                lineTo(9f, 5f)
                moveTo(5f, 5f)
                lineTo(5f, 9f)
                moveTo(19f, 5f)
                lineTo(5f, 19f)
                moveTo(19f, 5f)
                lineTo(15f, 5f)
                moveTo(19f, 5f)
                lineTo(19f, 9f)
            }
        }.build()
    }

    val Trophy: ImageVector by lazy {
        ImageVector.Builder(
            name = "Trophy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6f, 2f)
                lineTo(18f, 2f)
                lineTo(18f, 8f)
                curveTo(18f, 12f, 15f, 14f, 12f, 14f)
                curveTo(9f, 14f, 6f, 12f, 6f, 8f)
                close()
                moveTo(6f, 4f)
                curveTo(4f, 4f, 2f, 6f, 2f, 8f)
                curveTo(2f, 10f, 4f, 10f, 6f, 10f)
                moveTo(18f, 4f)
                curveTo(20f, 4f, 22f, 6f, 22f, 8f)
                curveTo(22f, 10f, 20f, 10f, 18f, 10f)
                moveTo(12f, 14f)
                lineTo(12f, 18f)
                moveTo(8f, 18f)
                lineTo(16f, 18f)
                moveTo(7f, 22f)
                lineTo(17f, 22f)
                moveTo(8f, 18f)
                lineTo(7f, 22f)
                moveTo(16f, 18f)
                lineTo(17f, 22f)
            }
        }.build()
    }

    val Medal: ImageVector by lazy {
        ImageVector.Builder(
            name = "Medal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Ribbon
                moveTo(8f, 2f)
                lineTo(6f, 10f)
                moveTo(16f, 2f)
                lineTo(18f, 10f)
                // Circle (drawn as 4 arcs)
                moveTo(12f, 10f)
                curveTo(14.76f, 10f, 17f, 12.24f, 17f, 15f)
                curveTo(17f, 17.76f, 14.76f, 20f, 12f, 20f)
                curveTo(9.24f, 20f, 7f, 17.76f, 7f, 15f)
                curveTo(7f, 12.24f, 9.24f, 10f, 12f, 10f)
            }
        }.build()
    }

    val Timer: ImageVector by lazy {
        ImageVector.Builder(
            name = "Timer",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Circle
                moveTo(12f, 4f)
                curveTo(16.42f, 4f, 20f, 7.58f, 20f, 12f)
                curveTo(20f, 16.42f, 16.42f, 20f, 12f, 20f)
                curveTo(7.58f, 20f, 4f, 16.42f, 4f, 12f)
                curveTo(4f, 7.58f, 7.58f, 4f, 12f, 4f)
                // Hands
                moveTo(12f, 12f)
                lineTo(12f, 8f)
                moveTo(12f, 12f)
                lineTo(15f, 12f)
            }
        }.build()
    }

    val PlayArrow: ImageVector by lazy {
        ImageVector.Builder(
            name = "PlayArrow",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(8f, 5f)
                lineTo(19f, 12f)
                lineTo(8f, 19f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 4f)
                lineTo(10f, 4f)
                lineTo(10f, 20f)
                lineTo(6f, 20f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(14f, 4f)
                lineTo(18f, 4f)
                lineTo(18f, 20f)
                lineTo(14f, 20f)
                close()
            }
        }.build()
    }

    val Stop: ImageVector by lazy {
        ImageVector.Builder(
            name = "Stop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 6f)
                lineTo(18f, 6f)
                lineTo(18f, 18f)
                lineTo(6f, 18f)
                close()
            }
        }.build()
    }

    val Undo: ImageVector by lazy {
        ImageVector.Builder(
            name = "Undo",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7f)
                lineTo(7f, 3f)
                moveTo(3f, 7f)
                lineTo(7f, 11f)
                moveTo(3f, 7f)
                lineTo(14f, 7f)
                curveTo(18f, 7f, 21f, 10f, 21f, 14f)
                curveTo(21f, 18f, 18f, 21f, 14f, 21f)
                lineTo(10f, 21f)
            }
        }.build()
    }

    val CheckCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "CheckCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Circle
                moveTo(12f, 2f)
                curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f)
                curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f)
                curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f)
                curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f)
                // Check
                moveTo(9f, 12f)
                lineTo(11f, 14f)
                lineTo(15f, 10f)
            }
        }.build()
    }

    val Share: ImageVector by lazy {
        ImageVector.Builder(
            name = "Share",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Top circle
                moveTo(18f, 3f)
                curveTo(19.66f, 3f, 21f, 4.34f, 21f, 6f)
                curveTo(21f, 7.66f, 19.66f, 9f, 18f, 9f)
                curveTo(16.34f, 9f, 15f, 7.66f, 15f, 6f)
                curveTo(15f, 4.34f, 16.34f, 3f, 18f, 3f)
                // Middle circle
                moveTo(6f, 9f)
                curveTo(7.66f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 7.66f, 15f, 6f, 15f)
                curveTo(4.34f, 15f, 3f, 13.66f, 3f, 12f)
                curveTo(3f, 10.34f, 4.34f, 9f, 6f, 9f)
                // Bottom circle
                moveTo(18f, 15f)
                curveTo(19.66f, 15f, 21f, 16.34f, 21f, 18f)
                curveTo(21f, 19.66f, 19.66f, 21f, 18f, 21f)
                curveTo(16.34f, 21f, 15f, 19.66f, 15f, 18f)
                curveTo(15f, 16.34f, 16.34f, 15f, 18f, 15f)
                // Lines
                moveTo(8.59f, 13.51f)
                lineTo(15.42f, 17.49f)
                moveTo(15.41f, 6.51f)
                lineTo(8.59f, 10.49f)
            }
        }.build()
    }

    val Download: ImageVector by lazy {
        ImageVector.Builder(
            name = "Download",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 15f)
                lineTo(21f, 19f)
                curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
                lineTo(5f, 21f)
                curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                lineTo(3f, 15f)
                moveTo(7f, 10f)
                lineTo(12f, 15f)
                lineTo(17f, 10f)
                moveTo(12f, 15f)
                lineTo(12f, 3f)
            }
        }.build()
    }

    val Calendar: ImageVector by lazy {
        ImageVector.Builder(
            name = "Calendar",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 6f)
                curveTo(3f, 4.9f, 3.9f, 4f, 5f, 4f)
                lineTo(19f, 4f)
                curveTo(20.1f, 4f, 21f, 4.9f, 21f, 6f)
                lineTo(21f, 20f)
                curveTo(21f, 21.1f, 20.1f, 22f, 19f, 22f)
                lineTo(5f, 22f)
                curveTo(3.9f, 22f, 3f, 21.1f, 3f, 20f)
                close()
                moveTo(8f, 2f)
                lineTo(8f, 6f)
                moveTo(16f, 2f)
                lineTo(16f, 6f)
                moveTo(3f, 10f)
                lineTo(21f, 10f)
            }
        }.build()
    }

    val Location: ImageVector by lazy {
        ImageVector.Builder(
            name = "Location",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 20f, 14f, 20f, 10f)
                curveTo(20f, 5.58f, 16.42f, 2f, 12f, 2f)
                curveTo(7.58f, 2f, 4f, 5.58f, 4f, 10f)
                curveTo(4f, 14f, 12f, 21f, 12f, 21f)
                close()
                // Inner dot
                moveTo(12f, 7f)
                curveTo(13.66f, 7f, 15f, 8.34f, 15f, 10f)
                curveTo(15f, 11.66f, 13.66f, 13f, 12f, 13f)
                curveTo(10.34f, 13f, 9f, 11.66f, 9f, 10f)
                curveTo(9f, 8.34f, 10.34f, 7f, 12f, 7f)
            }
        }.build()
    }

    val People: ImageVector by lazy {
        ImageVector.Builder(
            name = "People",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Head
                moveTo(12f, 2f)
                curveTo(14.21f, 2f, 16f, 3.79f, 16f, 6f)
                curveTo(16f, 8.21f, 14.21f, 10f, 12f, 10f)
                curveTo(9.79f, 10f, 8f, 8.21f, 8f, 6f)
                curveTo(8f, 3.79f, 9.79f, 2f, 12f, 2f)
                // Body
                moveTo(4f, 21f)
                curveTo(4f, 17f, 7.58f, 14f, 12f, 14f)
                curveTo(16.42f, 14f, 20f, 17f, 20f, 21f)
            }
        }.build()
    }

    val Grid: ImageVector by lazy {
        ImageVector.Builder(
            name = "Grid",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 3f); lineTo(10f, 3f); lineTo(10f, 10f); lineTo(3f, 10f); close()
                moveTo(14f, 3f); lineTo(21f, 3f); lineTo(21f, 10f); lineTo(14f, 10f); close()
                moveTo(3f, 14f); lineTo(10f, 14f); lineTo(10f, 21f); lineTo(3f, 21f); close()
                moveTo(14f, 14f); lineTo(21f, 14f); lineTo(21f, 21f); lineTo(14f, 21f); close()
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "Settings",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Gear outer
                moveTo(12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
                curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                // Top notch
                moveTo(12f, 2f)
                lineTo(12f, 5f)
                moveTo(12f, 19f)
                lineTo(12f, 22f)
                moveTo(4.93f, 4.93f)
                lineTo(7.05f, 7.05f)
                moveTo(16.95f, 16.95f)
                lineTo(19.07f, 19.07f)
                moveTo(2f, 12f)
                lineTo(5f, 12f)
                moveTo(19f, 12f)
                lineTo(22f, 12f)
                moveTo(4.93f, 19.07f)
                lineTo(7.05f, 16.95f)
                moveTo(16.95f, 7.05f)
                lineTo(19.07f, 4.93f)
            }
        }.build()
    }

    val Warning: ImageVector by lazy {
        ImageVector.Builder(
            name = "Warning",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2f)
                lineTo(22f, 20f)
                lineTo(2f, 20f)
                close()
                moveTo(12f, 9f)
                lineTo(12f, 13f)
                moveTo(12f, 17f)
                lineTo(12.01f, 17f)
            }
        }.build()
    }

    val Wifi: ImageVector by lazy {
        ImageVector.Builder(
            name = "Wifi",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12.55f)
                curveTo(7.97f, 10.01f, 11.88f, 10.01f, 12f, 10f)
                curveTo(12.12f, 10.01f, 16.03f, 10.01f, 19f, 12.55f)
                moveTo(1.42f, 9f)
                curveTo(5.09f, 5.62f, 9.35f, 4f, 12f, 4f)
                curveTo(14.65f, 4f, 18.91f, 5.62f, 22.58f, 9f)
                moveTo(8.53f, 16.11f)
                curveTo(9.88f, 14.94f, 11.37f, 14.5f, 12f, 14.5f)
                curveTo(12.63f, 14.5f, 14.12f, 14.94f, 15.47f, 16.11f)
                moveTo(12f, 20f)
                lineTo(12.01f, 20f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder(
            name = "Close",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(18f, 6f)
                lineTo(6f, 18f)
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }.build()
    }

    val Add: ImageVector by lazy {
        ImageVector.Builder(
            name = "Add",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 5f)
                lineTo(12f, 19f)
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }.build()
    }

    val Remove: ImageVector by lazy {
        ImageVector.Builder(
            name = "Remove",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
            }
        }.build()
    }

    val Tv: ImageVector by lazy {
        ImageVector.Builder(
            name = "Tv",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 4f)
                lineTo(22f, 4f)
                lineTo(22f, 16f)
                lineTo(2f, 16f)
                close()
                moveTo(8f, 20f)
                lineTo(16f, 20f)
                moveTo(12f, 16f)
                lineTo(12f, 20f)
            }
        }.build()
    }
}

package com.sudipdas.clearmail.core.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom vector icon suite for ClearMail (zero standard emojis).
 */
object ClearMailIcons {

    private fun vector(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    private fun ImageVector.Builder.strokePath(pathData: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathData
        )
    }

    val Home: ImageVector by lazy {
        vector("CM_Home") {
            strokePath {
                moveTo(3f, 10.5f)
                lineTo(12f, 3f)
                lineTo(21f, 10.5f)
                moveTo(5.5f, 9.5f)
                verticalLineTo(20f)
                horizontalLineTo(18.5f)
                verticalLineTo(9.5f)
                moveTo(9.5f, 20f)
                verticalLineTo(14f)
                horizontalLineTo(14.5f)
                verticalLineTo(20f)
            }
        }
    }

    val Clean: ImageVector by lazy {
        vector("CM_Clean") {
            strokePath {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
                moveTo(9f, 7f)
                verticalLineTo(4.5f)
                horizontalLineTo(15f)
                verticalLineTo(7f)
                moveTo(6.5f, 7f)
                lineTo(7.5f, 20f)
                horizontalLineTo(16.5f)
                lineTo(17.5f, 7f)
                moveTo(10f, 11f)
                verticalLineTo(16.5f)
                moveTo(14f, 11f)
                verticalLineTo(16.5f)
            }
        }
    }

    val Send: ImageVector by lazy {
        vector("CM_Send") {
            strokePath {
                moveTo(21f, 3f)
                lineTo(10f, 14f)
                moveTo(21f, 3f)
                lineTo(14.5f, 21f)
                lineTo(10f, 14f)
                lineTo(3f, 9.5f)
                close()
            }
        }
    }

    val Shield: ImageVector by lazy {
        vector("CM_Shield") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(20f, 6f)
                verticalLineTo(12f)
                curveTo(20f, 16.5f, 16.5f, 19.5f, 12f, 21f)
                curveTo(7.5f, 19.5f, 4f, 16.5f, 4f, 12f)
                verticalLineTo(6f)
                close()
                moveTo(9f, 12.2f)
                lineTo(11f, 14.2f)
                lineTo(15.2f, 10f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        vector("CM_Settings") {
            strokePath {
                moveTo(12f, 9f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                arcToRelative(3f, 3f, 0f, true, false, 0f, -6f)
                moveTo(12f, 3f)
                verticalLineTo(5.2f)
                moveTo(12f, 18.8f)
                verticalLineTo(21f)
                moveTo(3f, 12f)
                horizontalLineTo(5.2f)
                moveTo(18.8f, 12f)
                horizontalLineTo(21f)
                moveTo(5.6f, 5.6f)
                lineTo(7.2f, 7.2f)
                moveTo(16.8f, 16.8f)
                lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f)
                lineTo(16.8f, 7.2f)
                moveTo(7.2f, 16.8f)
                lineTo(5.6f, 18.4f)
            }
        }
    }

    val Mail: ImageVector by lazy {
        vector("CM_Mail") {
            strokePath {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
                verticalLineTo(18f)
                horizontalLineTo(3f)
                close()
                moveTo(3f, 7f)
                lineTo(12f, 13f)
                lineTo(21f, 7f)
            }
        }
    }

    val Sms: ImageVector by lazy {
        vector("CM_Sms") {
            strokePath {
                moveTo(4f, 5f)
                horizontalLineTo(20f)
                verticalLineTo(16f)
                horizontalLineTo(9f)
                lineTo(4f, 20f)
                close()
                moveTo(8f, 9.5f)
                horizontalLineTo(16f)
                moveTo(8f, 12.8f)
                horizontalLineTo(13f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        vector("CM_Bell") {
            strokePath {
                moveTo(6f, 16f)
                verticalLineTo(10.5f)
                curveTo(6f, 7f, 8.7f, 4.5f, 12f, 4.5f)
                curveTo(15.3f, 4.5f, 18f, 7f, 18f, 10.5f)
                verticalLineTo(16f)
                moveTo(4f, 16f)
                horizontalLineTo(20f)
                moveTo(10f, 19f)
                curveTo(10.5f, 20f, 11.2f, 20.5f, 12f, 20.5f)
                curveTo(12.8f, 20.5f, 13.5f, 20f, 14f, 19f)
            }
        }
    }

    val Ban: ImageVector by lazy {
        vector("CM_Ban") {
            strokePath {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, 18f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, -18f)
                moveTo(5.8f, 5.8f)
                lineTo(18.2f, 18.2f)
            }
        }
    }

    val Spark: ImageVector by lazy {
        vector("CM_Spark") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(13.8f, 9.2f)
                lineTo(20f, 11f)
                lineTo(13.8f, 12.8f)
                lineTo(12f, 19f)
                lineTo(10.2f, 12.8f)
                lineTo(4f, 11f)
                lineTo(10.2f, 9.2f)
                close()
            }
        }
    }

    val Download: ImageVector by lazy {
        vector("CM_Download") {
            strokePath {
                moveTo(12f, 3.5f)
                verticalLineTo(15f)
                moveTo(7.5f, 10.5f)
                lineTo(12f, 15f)
                lineTo(16.5f, 10.5f)
                moveTo(4f, 19.5f)
                horizontalLineTo(20f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        vector("CM_Refresh") {
            strokePath {
                moveTo(20f, 12f)
                arcToRelative(8f, 8f, 0f, true, true, -2.3f, -5.7f)
                moveTo(20f, 4f)
                verticalLineTo(8.5f)
                horizontalLineTo(15.5f)
            }
        }
    }

    val Document: ImageVector by lazy {
        vector("CM_Document") {
            strokePath {
                moveTo(6f, 3f)
                horizontalLineTo(14f)
                lineTo(19f, 8f)
                verticalLineTo(21f)
                horizontalLineTo(6f)
                close()
                moveTo(14f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(19f)
                moveTo(9f, 13f)
                horizontalLineTo(15.5f)
                moveTo(9f, 16.5f)
                horizontalLineTo(14f)
            }
        }
    }

    val Check: ImageVector by lazy {
        vector("CM_Check") {
            strokePath {
                moveTo(4.5f, 12.5f)
                lineTo(9.5f, 17.5f)
                lineTo(19.5f, 7f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        vector("CM_Plus") {
            strokePath {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Close: ImageVector by lazy {
        vector("CM_Close") {
            strokePath {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        vector("CM_Clock") {
            strokePath {
                moveTo(12f, 3.5f)
                arcToRelative(8.5f, 8.5f, 0f, true, false, 0f, 17f)
                arcToRelative(8.5f, 8.5f, 0f, true, false, 0f, -17f)
                moveTo(12f, 7.5f)
                verticalLineTo(12f)
                lineTo(15.5f, 14f)
            }
        }
    }

    val Star: ImageVector by lazy {
        vector("CM_Star") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(14.7f, 9f)
                lineTo(20.7f, 9.8f)
                lineTo(16.3f, 14.1f)
                lineTo(17.4f, 20f)
                lineTo(12f, 17.1f)
                lineTo(6.6f, 20f)
                lineTo(7.7f, 14.1f)
                lineTo(3.3f, 9.8f)
                lineTo(9.3f, 9f)
                close()
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        vector("CM_ArrowBack") {
            strokePath {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }
}

package com.ailo.langile.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Hand-built outline icons that follow the 1.8px rounded stroke language of the
 * AILO interface, so the Android app keeps the same look as the design.
 */
object AiloIcons {

    private fun stroke(name: String, vararg paths: String): ImageVector {
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        paths.forEach { data ->
            builder.addPath(
                pathData = addPathNodes(data),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return builder.build()
    }

    private fun filled(name: String, path: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(path),
            fill = SolidColor(Color.Black),
        ).build()

    val Home: ImageVector by lazy {
        stroke(
            "Home",
            "M3.5 10.8 L12 3.8 L20.5 10.8 V19.2 A1.8 1.8 0 0 1 18.7 21 H5.3 A1.8 1.8 0 0 1 3.5 19.2 Z",
            "M9 21 V14.2 H15 V21",
        )
    }

    val Schedule: ImageVector by lazy {
        stroke(
            "Schedule",
            "M5.5 5 H18.5 A2.5 2.5 0 0 1 21 7.5 V18.5 A2.5 2.5 0 0 1 18.5 21 H5.5 A2.5 2.5 0 0 1 3 18.5 V7.5 A2.5 2.5 0 0 1 5.5 5 Z",
            "M7.5 3 V7 M16.5 3 V7 M3 9.5 H21",
            "M8 14 H11 M8 17.5 H15",
        )
    }

    val People: ImageVector by lazy {
        stroke(
            "People",
            "M9 4.8 A3.2 3.2 0 1 0 9 11.2 A3.2 3.2 0 1 0 9 4.8 Z",
            "M3.5 20 C3.5 16.3 6 14 9 14 C12 14 14.5 16.3 14.5 20",
            "M15.5 5.2 A3.2 3.2 0 0 1 15.5 10.8",
            "M17 14.2 C19.1 15 20.5 17 20.5 20",
        )
    }

    val Document: ImageVector by lazy {
        stroke(
            "Document",
            "M6.5 3.5 H14.7 L19.5 8 V20.5 H6.5 Z",
            "M14.5 3.8 V8.4 H19.1",
            "M9.5 13 H16.5 M9.5 16.5 H14.5",
        )
    }

    val Clock: ImageVector by lazy {
        stroke(
            "Clock",
            "M12 3 A9 9 0 1 0 12 21 A9 9 0 1 0 12 3 Z",
            "M12 7 V12 L15 14",
        )
    }

    val ChevronDown: ImageVector by lazy {
        stroke("ChevronDown", "M6 9 L12 15 L18 9")
    }

    val ChevronRight: ImageVector by lazy {
        stroke("ChevronRight", "M9 5 L16 12 L9 19")
    }

    val ArrowLeft: ImageVector by lazy {
        stroke("ArrowLeft", "M19 12 H5 M12 19 L5 12 L12 5")
    }

    val Mail: ImageVector by lazy {
        stroke(
            "Mail",
            "M4 6.5 H20 V17.5 H4 Z",
            "M4 7 L12 13 L20 7",
        )
    }

    val Lock: ImageVector by lazy {
        stroke(
            "Lock",
            "M6 10.5 H18 V20 H6 Z",
            "M8.5 10.5 V8 A3.5 3.5 0 0 1 15.5 8 V10.5",
        )
    }

    val Eye: ImageVector by lazy {
        stroke(
            "Eye",
            "M2.5 12 C2.5 12 6 6 12 6 C18 6 21.5 12 21.5 12 C21.5 12 18 18 12 18 C6 18 2.5 12 2.5 12 Z",
            "M12 9 A3 3 0 1 0 12 15 A3 3 0 1 0 12 9 Z",
        )
    }

    val EyeOff: ImageVector by lazy {
        stroke(
            "EyeOff",
            "M3 3 L21 21",
            "M10.6 6.2 A9.9 9.9 0 0 1 12 6 C18 6 21.5 12 21.5 12 A16 16 0 0 1 18.5 15.7",
            "M6.4 6.7 A16.5 16.5 0 0 0 2.5 12 C2.5 12 6 18 12 18 A9.6 9.6 0 0 0 16.2 17.1",
            "M9.9 9.9 A3 3 0 0 0 14.1 14.1",
        )
    }

    val FreeDay: ImageVector by lazy {
        stroke(
            "FreeDay",
            "M5.5 5 H18.5 A2.5 2.5 0 0 1 21 7.5 V18.5 A2.5 2.5 0 0 1 18.5 21 H5.5 A2.5 2.5 0 0 1 3 18.5 V7.5 A2.5 2.5 0 0 1 5.5 5 Z",
            "M7.5 3 V7 M16.5 3 V7 M3 9.5 H21",
            "M8.5 14.5 L11 17 L15.5 12.5",
        )
    }

    val Swap: ImageVector by lazy {
        stroke(
            "Swap",
            "M4 8 H17 L14 5",
            "M20 16 H7 L10 19",
        )
    }

    val IdCard: ImageVector by lazy {
        stroke(
            "IdCard",
            "M3.5 5.5 H20.5 V18.5 H3.5 Z",
            "M8.5 10 A2 2 0 1 0 8.5 14 A2 2 0 1 0 8.5 10 Z",
            "M5.8 16.2 C6.1 14.5 7.2 13.7 8.5 13.7 C9.8 13.7 10.9 14.5 11.2 16.2",
            "M14 10 H18 M14 13 H18",
        )
    }

    val Logout: ImageVector by lazy {
        stroke(
            "Logout",
            "M10 4 H5 V20 H10",
            "M14 8 L18 12 L14 16",
            "M9 12 H18",
        )
    }

    val Info: ImageVector by lazy {
        stroke(
            "Info",
            "M12 3 A9 9 0 1 0 12 21 A9 9 0 1 0 12 3 Z",
            "M12 11 V16.5 M12 7.6 V7.7",
        )
    }

    val Check: ImageVector by lazy {
        stroke("Check", "M5 12.5 L9.5 17 L19 7.5")
    }

    /** Apple glyph used by the social sign-in button. */
    val Apple: ImageVector by lazy {
        filled(
            "Apple",
            "M16.365 1.43 C16.365 2.57 15.905 3.63 15.155 4.44 C14.345 5.31 13.025 5.98 11.935 5.89 " +
                "C11.805 4.78 12.365 3.61 13.125 2.84 C13.965 1.98 15.405 1.34 16.365 1.43 Z " +
                "M20.94 17.1 C20.39 18.38 20.12 18.95 19.41 20.08 C18.42 21.66 17.02 23.63 15.29 23.64 " +
                "C13.75 23.66 13.36 22.64 11.27 22.65 C9.18 22.66 8.75 23.66 7.21 23.64 " +
                "C5.48 23.62 4.15 21.85 3.16 20.27 C0.39 15.85 0.1 10.66 1.81 7.9 " +
                "C3.02 5.94 4.94 4.79 6.75 4.79 C8.59 4.79 9.75 5.8 11.27 5.8 " +
                "C12.75 5.8 13.65 4.79 15.78 4.79 C17.39 4.79 19.1 5.67 20.32 7.19 " +
                "C16.33 9.38 16.98 15.09 20.94 17.1 Z",
        )
    }
}

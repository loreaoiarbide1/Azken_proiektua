package com.ailo.langile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailo.langile.ui.theme.Coral
import com.ailo.langile.ui.theme.GreenDeep
import com.ailo.langile.ui.theme.Green800
import com.ailo.langile.ui.theme.Manrope
import com.ailo.langile.ui.theme.Mint3
import com.ailo.langile.ui.theme.Muted
import com.ailo.langile.ui.theme.White

/**
 * Shared layout for the sections that are still being built. It mirrors the
 * `.placeholder-page` block of the design: rotated icon, eyebrow, big title,
 * short description and one primary action, centred in the content area.
 */
@Composable
fun PlaceholderPage(
    eyebrow: String,
    title: String,
    description: String,
    icon: ImageVector,
    action: String,
    onAction: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .rotate(-3f)
                    .background(Mint3, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Green800,
                    modifier = Modifier
                        .size(38.dp)
                        .rotate(3f),
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = eyebrow,
                color = Coral,
                fontFamily = Manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.sp,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = title,
                color = GreenDeep,
                fontFamily = Manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 29.sp,
                lineHeight = 34.sp,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(13.dp))

            Text(
                text = description,
                color = Muted,
                fontFamily = Manrope,
                fontSize = 13.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 300.dp),
            )

            Spacer(Modifier.height(25.dp))

            Surface(
                onClick = onAction,
                color = Green800,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = action,
                    color = White,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 19.dp, vertical = 13.dp),
                )
            }
        }
    }
}

package com.ailo.langile.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailo.langile.R
import com.ailo.langile.ui.theme.BrandFont
import com.ailo.langile.ui.theme.Green800

@Composable
fun BrandMark(
    size: Dp = 30.dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(R.drawable.ic_ailo_mark),
        contentDescription = "ALLO",
        modifier = modifier.size(size),
    )
}

@Composable
fun BrandWordmark(
    fontSize: TextUnit = 15.sp,
    color: androidx.compose.ui.graphics.Color = Green800,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "ALLO",
        modifier = modifier,
        color = color,
        fontFamily = BrandFont,
        fontWeight = FontWeight.Normal,
        fontSize = fontSize,
        letterSpacing = (fontSize.value * 0.16f).sp,
    )
}

@Composable
fun BrandLockup(
    markSize: Dp = 30.dp,
    fontSize: TextUnit = 15.sp,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BrandMark(size = markSize)
        Spacer(Modifier.width(9.dp))
        BrandWordmark(fontSize = fontSize)
    }
}

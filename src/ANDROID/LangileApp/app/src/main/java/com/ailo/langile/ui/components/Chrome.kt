package com.ailo.langile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailo.langile.ui.icons.AiloIcons
import com.ailo.langile.ui.navigation.AppTab
import com.ailo.langile.ui.theme.Blue
import com.ailo.langile.ui.theme.BlueMist
import com.ailo.langile.ui.theme.Coral
import com.ailo.langile.ui.theme.CoralDark
import com.ailo.langile.ui.theme.Cream
import com.ailo.langile.ui.theme.Green800
import com.ailo.langile.ui.theme.Ink
import com.ailo.langile.ui.theme.Line
import com.ailo.langile.ui.theme.Manrope
import com.ailo.langile.ui.theme.Mint2
import com.ailo.langile.ui.theme.Muted
import com.ailo.langile.ui.theme.NavMuted
import com.ailo.langile.ui.theme.White

@Composable
fun AiloTopBar(
    onBrandClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxWidth(), color = Cream) {
        Column(Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBrandClick)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandLockup()
                }

                Spacer(Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onProfileClick)
                        .padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Kaixo,",
                            color = Muted,
                            fontFamily = Manrope,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                        )
                        Text(
                            text = "Ane Garate",
                            color = Ink,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                        )
                    }
                    Spacer(Modifier.width(9.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Green800, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "AG",
                            color = White,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    Icon(
                        imageVector = AiloIcons.ChevronDown,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Line),
            )
        }
    }
}

@Composable
fun AiloBottomBar(
    current: AppTab,
    onSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = White,
        shadowElevation = 14.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(72.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == current
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelected(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(29.dp)
                            .background(
                                color = if (selected) Mint2 else Color.Transparent,
                                shape = RoundedCornerShape(18.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) Green800 else NavMuted,
                            modifier = Modifier.size(21.dp),
                        )
                        if (tab == AppTab.Requests) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-9).dp, y = 3.dp)
                                    .size(6.dp)
                                    .background(Coral, CircleShape)
                                    .border(1.5.dp, White, CircleShape),
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) Green800 else NavMuted,
                        fontFamily = Manrope,
                        fontSize = 9.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = Ink,
            fontFamily = Manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            letterSpacing = (-0.32).sp,
        )
        Spacer(Modifier.weight(1f))
        if (action != null && onAction != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = action,
                    color = CoralDark,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                )
                Icon(
                    imageVector = AiloIcons.ChevronRight,
                    contentDescription = null,
                    tint = CoralDark,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
fun BetaChip(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = BlueMist,
        shape = CircleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(5.dp)
                    .background(Blue, CircleShape),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Beta",
                color = Blue,
                fontFamily = Manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.3.sp,
            )
        }
    }
}

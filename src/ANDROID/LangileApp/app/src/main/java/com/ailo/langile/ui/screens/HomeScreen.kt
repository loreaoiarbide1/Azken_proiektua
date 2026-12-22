package com.ailo.langile.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailo.langile.ui.components.BetaChip
import com.ailo.langile.ui.components.SectionHeader
import com.ailo.langile.ui.icons.AiloIcons
import com.ailo.langile.ui.theme.Blue
import com.ailo.langile.ui.theme.BlueMist
import com.ailo.langile.ui.theme.Coral
import com.ailo.langile.ui.theme.CoralMist
import com.ailo.langile.ui.theme.GreenDeep
import com.ailo.langile.ui.theme.GreenPale
import com.ailo.langile.ui.theme.GreenSoft
import com.ailo.langile.ui.theme.Green800
import com.ailo.langile.ui.theme.Green900
import com.ailo.langile.ui.theme.Ink
import com.ailo.langile.ui.theme.Line
import com.ailo.langile.ui.theme.LineSoft
import com.ailo.langile.ui.theme.Manrope
import com.ailo.langile.ui.theme.Mint
import com.ailo.langile.ui.theme.Mist
import com.ailo.langile.ui.theme.Muted
import com.ailo.langile.ui.theme.MutedPale
import com.ailo.langile.ui.theme.MutedSoft
import com.ailo.langile.ui.theme.RoleText
import com.ailo.langile.ui.theme.White

/**
 * Datu-eredua hurrengo egunetako txanden informazioa gordetzeko.
 */
private data class UpcomingShift(
    val day: String,
    val date: String,
    val title: String,
    val detail: String,
    val hours: String,
)

/**
 * Hurrengo egunetako txanden adibide-datuak.
 */
private val upcomingShifts = listOf(
    UpcomingShift("EK.", "18", "Goizeko txanda", "08:00 – 15:00 · Sukaldea", "8h"),
    UpcomingShift("OR.", "19", "Arratsaldeko txanda", "15:00 – 00:00 · Jangela", "8h"),
)

/**
 * Hasierako pantaila nagusia (Home Screen).
 * Gaurko txanda fitxatu, datozen txandak kontsultatu eta ekintza azkarrak bideratzeko aukera ematen du.
 *
 * @param onSeeAllSchedule Ordutegi osoa ikusteko nabigazio-ekintza.
 * @param onFreeDay Egun librea eskatzeko nabigazio-ekintza.
 * @param onSwapShift Txanda aldatzeko eskaera egiteko nabigazio-ekintza.
 */
@Composable
fun HomeScreen(
    onSeeAllSchedule: () -> Unit,
    onFreeDay: () -> Unit,
    onSwapShift: () -> Unit,
) {
    // Sarrera/Irteera fitxatzearen egoera lokalki kudeatzeko aldagaia
    var clockedIn by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(24.dp))

        // Uneko data erakusten duen testua
        Text(
            text = "ASTELEHENA, EKAINAK 17",
            color = Coral,
            fontFamily = Manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            letterSpacing = 1.3.sp,
        )

        Spacer(Modifier.height(20.dp))

        // Gaurko txandaren egoera eta fitxatzeko botoia
        ShiftCard(
            clockedIn = clockedIn,
            onClockClick = { clockedIn = !clockedIn },
        )

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            BetaChip()
        }

        Spacer(Modifier.height(22.dp))

        // Hurrengo txanden atalaren izenburua eta ikusi guztiak botoia
        SectionHeader(
            title = "Hurrengo egunak",
            action = "Ikusi guztiak",
            onAction = onSeeAllSchedule,
        )

        Spacer(Modifier.height(12.dp))

        // Hurrengo txanden zerrenda
        UpcomingShiftsCard()

        Spacer(Modifier.height(28.dp))

        // Ekintza azkarren atalaren izenburua
        SectionHeader(title = "Ekintza azkarrak")

        Spacer(Modifier.height(12.dp))

        // Ekintza azkarrak: Egun librea eta Txanda aldatu botoiak
        Row(Modifier.fillMaxWidth()) {
            QuickAction(
                modifier = Modifier.weight(1f),
                icon = AiloIcons.FreeDay,
                title = "Egun librea",
                subtitle = "Aukeratu eguna",
                tint = Coral,
                background = CoralMist,
                onClick = onFreeDay,
            )
            Spacer(Modifier.width(10.dp))
            QuickAction(
                modifier = Modifier.weight(1f),
                icon = AiloIcons.Swap,
                title = "Txanda aldatu",
                subtitle = "Aukeratu txanda",
                tint = Blue,
                background = BlueMist,
                onClick = onSwapShift,
            )
        }

        Spacer(Modifier.height(30.dp))
    }
}

/**
 * Gaurko txanda eta fitxatze-botoia (sarrera/irteera) bistaratzen dituen txartel nagusia.
 *
 * @param clockedIn Langilea fitxatuta dagoen ala ez adierazten du.
 * @param onClockClick Fitxatze botoia sakatzean exekutatuko den ekintza.
 */
@Composable
private fun ShiftCard(
    clockedIn: Boolean,
    onClockClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF174F3E), Green900),
                ),
            ),
    ) {
        // Atzeko planoko zirkulu graduatua Canvas bidez marraztuta
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Coral.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 1.02f, -size.height * 0.08f),
                    radius = size.width * 0.62f,
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 1.02f, -size.height * 0.08f),
            )
        }

        Column(Modifier.padding(21.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .background(Coral.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(Coral, CircleShape),
                    )
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "GAURKO TXANDA",
                    color = GreenPale,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    color = White.copy(alpha = 0.08f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, White.copy(alpha = 0.16f)),
                ) {
                    Text(
                        text = "EGOERA",
                        color = RoleText,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            // Txandaren ordutegia: Hasiera eta Amaiera orduak
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        text = "HASIERA",
                        color = GreenSoft,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 1.1.sp,
                    )
                    Text(
                        text = "15:30",
                        color = White,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        letterSpacing = (-0.4).sp,
                    )
                }

                TimeLine(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 13.dp),
                )

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "AMAIERA",
                        color = GreenSoft,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 1.1.sp,
                    )
                    Text(
                        text = "23:30",
                        color = White,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        letterSpacing = (-0.4).sp,
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Sarrera edo Irteera fitxatzeko botoi interaktiboa
            Surface(
                onClick = onClockClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                color = if (clockedIn) Coral else White,
                shape = RoundedCornerShape(13.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = AiloIcons.Clock,
                        contentDescription = null,
                        tint = if (clockedIn) White else GreenDeep,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = if (clockedIn) "Irteera fitxatu" else "Sarrera fitxatu",
                        color = if (clockedIn) White else GreenDeep,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

/**
 * Hasiera eta amaiera orduen arteko denbora-marra marrazten duen osagaia (puntuak eta marra etena).
 */
@Composable
private fun TimeLine(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.height(16.dp)) {
        val stroke = 1.dp.toPx()
        val dot = 3.dp.toPx()
        val centerY = size.height / 2f
        drawCircle(
            color = Coral,
            radius = dot,
            center = Offset(dot, centerY),
        )
        drawLine(
            color = Color(0xFF678A7E),
            start = Offset(dot * 2f, centerY),
            end = Offset(size.width - dot * 2f, centerY),
            strokeWidth = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
        )
        drawCircle(
            color = Coral,
            radius = dot,
            center = Offset(size.width - dot, centerY),
        )
    }
}

/**
 * Dagozkion txandak zerrendatuta erakusten dituen txartela.
 */
@Composable
private fun UpcomingShiftsCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = White,
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(1.dp, Line),
    ) {
        Column {
            upcomingShifts.forEachIndexed { index, shift ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(77.dp)
                        .padding(start = 12.dp, end = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DateBox(day = shift.day, date = shift.date)
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = shift.title,
                            color = Ink,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = shift.detail,
                            color = MutedSoft,
                            fontFamily = Manrope,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = Mist,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = shift.hours,
                            color = Muted,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        )
                    }
                }
                if (index != upcomingShifts.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 73.dp)
                            .height(1.dp)
                            .background(LineSoft),
                    )
                }
            }
        }
    }
}

/**
 * Txandaren asteko eguna eta hilabeteko eguna bistaratzen dituen koadro txikia.
 */
@Composable
private fun DateBox(day: String, date: String) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 52.dp)
            .background(Mint, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day,
                color = Green800,
                fontFamily = Manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 8.sp,
                letterSpacing = 0.6.sp,
            )
            Text(
                text = date,
                color = Green800,
                fontFamily = Manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                lineHeight = 21.sp,
            )
        }
    }
}

/**
 * Ekintza azkarretarako botoia (icono, titulu, azpititulu eta geziarekin).
 */
@Composable
private fun QuickAction(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier,
        color = White,
        shape = RoundedCornerShape(15.dp),
        border = BorderStroke(1.dp, Line),
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(33.dp)
                    .background(background, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Ink,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Muted,
                    fontFamily = Manrope,
                    fontSize = 8.sp,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = AiloIcons.ChevronRight,
                contentDescription = null,
                tint = MutedPale,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

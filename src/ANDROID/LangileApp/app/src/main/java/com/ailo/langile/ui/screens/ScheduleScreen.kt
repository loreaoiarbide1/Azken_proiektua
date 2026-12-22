package com.ailo.langile.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailo.langile.ui.icons.AiloIcons
import com.ailo.langile.ui.theme.Coral
import com.ailo.langile.ui.theme.Green800
import com.ailo.langile.ui.theme.GreenDeep
import com.ailo.langile.ui.theme.Ink
import com.ailo.langile.ui.theme.Line
import com.ailo.langile.ui.theme.LineSoft
import com.ailo.langile.ui.theme.Manrope
import com.ailo.langile.ui.theme.Muted
import com.ailo.langile.ui.theme.MutedSoft
import com.ailo.langile.ui.theme.ScheduleSummary
import com.ailo.langile.ui.theme.ScheduleSummaryLine
import com.ailo.langile.ui.theme.ToggleBack
import com.ailo.langile.ui.theme.White

/**
 * Egun bakoitzeko txandaren informazioa biltzen duen datu-eredua.
 */
private data class ShiftDay(
    val dayShort: String,
    val date: String,
    val dayName: String,
    val time: String?,
    val place: String?,
    val hours: String?,
    val isFree: Boolean = false,
)

/**
 * Asteko txanden adibide-datuak.
 */
private val week: List<ShiftDay> = listOf(
    ShiftDay("AL.", "17", "Astelehena", "15:30 – 23:30", "Jangela", "8h"),
    ShiftDay("AR.", "18", "Asteartea", "08:00 – 16:00", "Sukaldea", "8h"),
    ShiftDay("AZ.", "19", "Asteazkena", "16:00 – 00:00", "Jangela", "8h"),
    ShiftDay("OG.", "20", "Osteguna", null, null, null, isFree = true),
    ShiftDay("OR.", "21", "Ostirala", "12:00 – 20:00", "Terraza", "8h"),
    ShiftDay("LR.", "22", "Larunbata", "12:00 – 20:00", "Terraza", "8h"),
    ShiftDay("IG.", "23", "Igandea", null, null, null, isFree = true),
)

/**
 * Ordutegiaren pantaila nagusia (Schedule Screen).
 * Asteko egutegia, txanden laburpena eta xehetasunak (egun zein aste ikuspegi transformagarrian) erakusten ditu.
 */
@Composable
fun ScheduleScreen() {
    // Aukeratutako egunaren indizea eta ikuspegi mota (astea vs eguna)
    var selectedDay by rememberSaveable { mutableIntStateOf(0) }
    var weekView by rememberSaveable { mutableStateOf(true) }

    val selected = week[selectedDay]
    val visibleDays = if (weekView) week else listOf(selected)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(24.dp))

        // Izenburua eta Ikuspegi aldatzailea (Eguna/Astea)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Asteko ordutegia",
                    color = GreenDeep,
                    fontFamily = Manrope,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    letterSpacing = (-0.8).sp,
                )
            }
            ViewToggle(
                weekView = weekView,
                onWeekViewChange = { weekView = it },
            )
        }

        Spacer(Modifier.height(20.dp))

        // Asteko egutegiaren txartela (egunak hautatzeko)
        WeekCalendar(
            selectedDay = selectedDay,
            onSelectDay = { selectedDay = it },
        )

        Spacer(Modifier.height(15.dp))

        // Asteko ordutegiaren laburpen orokorra (orduak, lanegunak, atsedenak)
        WeekSummary()

        Spacer(Modifier.height(24.dp))

        // Xehetasunen atalaren izenburua
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (weekView) "Txanden xehetasuna" else "Egunaren xehetasuna",
                color = Ink,
                fontFamily = Manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                letterSpacing = (-0.32).sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (weekView) "40 ordu guztira" else selected.dayName,
                color = Muted,
                fontFamily = Manrope,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(12.dp))

        // Txanden zerrenda bistaratzea
        ShiftList(days = visibleDays)

        Spacer(Modifier.height(30.dp))
    }
}

/**
 * Ikuspegi aldatzailearen botoia (Eguna / Astea aukeratzeko).
 */
@Composable
private fun ViewToggle(
    weekView: Boolean,
    onWeekViewChange: (Boolean) -> Unit,
) {
    Surface(color = ToggleBack, shape = RoundedCornerShape(11.dp)) {
        Row(Modifier.padding(3.dp)) {
            ToggleOption(
                text = "Eguna",
                selected = !weekView,
                onClick = { onWeekViewChange(false) },
            )
            ToggleOption(
                text = "Astea",
                selected = weekView,
                onClick = { onWeekViewChange(true) },
            )
        }
    }
}

/**
 * Ikuspegi aldatzailearen aukera bakoitza.
 */
@Composable
private fun ToggleOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) White else Color.Transparent,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = if (selected) 2.dp else 0.dp,
    ) {
        Text(
            text = text,
            color = if (selected) Green800 else Muted,
            fontFamily = Manrope,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
        )
    }
}

/**
 * Asteko egunak hautatzeko egutegi interaktiboa.
 */
@Composable
private fun WeekCalendar(
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = White,
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, Line),
        shadowElevation = 4.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CalendarArrow(previous = true)
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "17–23 Ekaina",
                        color = Ink,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "2024",
                        color = MutedSoft,
                        fontFamily = Manrope,
                        fontSize = 10.sp,
                    )
                }
                Spacer(Modifier.weight(1f))
                CalendarArrow(previous = false)
            }

            Box(Modifier.fillMaxWidth().height(1.dp).background(LineSoft))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 12.dp),
            ) {
                week.forEachIndexed { index, day ->
                    val isSelected = index == selectedDay
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(61.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(if (isSelected) Green800 else Color.Transparent)
                            .clickable { onSelectDay(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = day.dayShort,
                            color = if (isSelected) White else MutedSoft,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.sp,
                            letterSpacing = 0.3.sp,
                        )
                        Text(
                            text = day.date,
                            color = if (isSelected) White else MutedSoft,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 18.sp,
                        )
                        Box(
                            Modifier
                                .size(4.dp)
                                .background(
                                    color = when {
                                        day.isFree -> Color.Transparent
                                        isSelected -> Color(0xFFFFAD98)
                                        else -> Coral
                                    },
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Egutegiko gezi botoia (aurreko edo hurrengo astera joateko).
 */
@Composable
private fun CalendarArrow(previous: Boolean) {
    Surface(
        modifier = Modifier.size(33.dp),
        color = White,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Line),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = AiloIcons.ChevronRight,
                contentDescription = if (previous) "Aurreko astea" else "Hurrengo astea",
                tint = Green800,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(if (previous) 180f else 0f),
            )
        }
    }
}

/**
 * Asteko txanden estatistika orokorren koadroa (ordua, lanegunak, atseden egunak).
 */
@Composable
private fun WeekSummary() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ScheduleSummary,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Line),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp),
        ) {
            SummaryCell("ASTEKO ORDUAK", "40h", Modifier.weight(1f))
            SummaryDivider()
            SummaryCell("LANEGUNAK", "5 egun", Modifier.weight(1f))
            SummaryDivider()
            SummaryCell("ATSEDENA", "2 egun", Modifier.weight(1f))
        }
    }
}

/**
 * Laburpeneko zutabeen arteko banatzaile bertikala.
 */
@Composable
private fun SummaryDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(30.dp)
            .background(ScheduleSummaryLine),
    )
}

/**
 * Laburpeneko gelaxka bakoitza (titulua eta balioa).
 */
@Composable
private fun SummaryCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            color = Muted,
            fontFamily = Manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 7.sp,
            letterSpacing = 0.5.sp,
        )
        Text(
            text = value,
            color = Green800,
            fontFamily = Manrope,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
        )
    }
}

/**
 * Hautatutako egunetako txanden xehetasun-zerrenda.
 */
@Composable
private fun ShiftList(days: List<ShiftDay>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = White,
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(1.dp, Line),
    ) {
        Column {
            days.forEachIndexed { index, day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp)
                        .padding(start = 11.dp, end = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.width(34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = day.dayShort,
                            color = if (day.isFree) MutedSoft else MutedSoft,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 7.sp,
                        )
                        Text(
                            text = day.date,
                            color = if (day.isFree) MutedSoft else GreenDeep,
                            fontFamily = Manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    Spacer(Modifier.width(11.dp))
                    Box(
                        Modifier
                            .size(width = 3.dp, height = 34.dp)
                            .background(
                                color = if (day.isFree) Color(0xFFCBD3CF) else Coral,
                                shape = RoundedCornerShape(4.dp),
                            ),
                    )
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (day.isFree) "Atseden eguna" else day.time.orEmpty(),
                            color = if (day.isFree) Color(0xFF77827E) else Color(0xFF263B34),
                            fontFamily = Manrope,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (day.isFree) "Egun librea" else day.place.orEmpty(),
                            color = MutedSoft,
                            fontFamily = Manrope,
                            fontSize = 9.sp,
                        )
                    }
                    if (!day.isFree) {
                        Surface(
                            color = Color(0xFFEEF2EF),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = day.hours.orEmpty(),
                                color = Color(0xFF536660),
                                fontFamily = Manrope,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
                if (index != days.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 56.dp)
                            .height(1.dp)
                            .background(LineSoft),
                    )
                }
            }
        }
    }
}

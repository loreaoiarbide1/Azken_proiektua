package com.ailo.langile.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ailo.langile.ui.components.BrandMark
import com.ailo.langile.ui.components.BrandWordmark
import com.ailo.langile.ui.icons.AiloIcons
import com.ailo.langile.ui.theme.CoralDark
import com.ailo.langile.ui.theme.Green800
import com.ailo.langile.ui.theme.GreenDeep
import com.ailo.langile.ui.theme.Ink
import com.ailo.langile.ui.theme.Line
import com.ailo.langile.ui.theme.Manrope
import com.ailo.langile.ui.theme.Mint3
import com.ailo.langile.ui.theme.Muted
import com.ailo.langile.ui.theme.MutedPale
import com.ailo.langile.ui.theme.White

/**
 * Saioa hasteko pantaila (Login Screen).
 * Erabiltzailearen posta elektronikoa eta pasahitza sartzeko testu-eremuak eta "Sartu" botoia ditu.
 *
 * @param onLogin Saioa hasteko botoia sakatzean exekutatzen den ekintza.
 */
@Composable
fun LoginScreen(onLogin: () -> Unit) {
    // Sartutako posta eta pasahitzaren egoera lokala
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
    ) {
        // Atzeko planoko zirkulu berde apalak
        LoginBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(26.dp))

            // AILO marka eta logotipoa
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(size = 64.dp)
                Spacer(Modifier.width(12.dp))
                BrandWordmark(fontSize = 50.sp)
            }

            Spacer(Modifier.height(28.dp))

            // Ongietorri testuak
            Text(
                text = "Ongi etorri!",
                color = GreenDeep,
                fontFamily = Manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                letterSpacing = (-1.2).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Sartu zure kontuan jarraitzeko",
                color = Muted,
                fontFamily = Manrope,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(28.dp))

            // Posta elektronikoaren testu-eremua
            AiloField(
                label = "Posta elektronikoa",
                value = email,
                onValueChange = { email = it },
                example = "izena@ailo.eus",
                leadingIcon = AiloIcons.Mail,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            )

            Spacer(Modifier.height(14.dp))

            // Pasahitzaren testu-eremua
            AiloField(
                label = "Pasahitza",
                value = password,
                onValueChange = { password = it },
                example = "••••••••",
                leadingIcon = AiloIcons.Lock,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                isPassword = true,
            )

            Spacer(Modifier.height(16.dp))

            // Saioa hasteko "Sartu" botoia
            Surface(
                onClick = onLogin,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                color = Green800,
                shape = RoundedCornerShape(13.dp),
                shadowElevation = 8.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Sartu",
                        color = White,
                        fontFamily = Manrope,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Pasahitza ahaztu duzu botoia
            Text(
                text = "Pasahitza ahaztu duzu?",
                color = CoralDark,
                fontFamily = Manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )

            Spacer(Modifier.height(18.dp))
        }
    }
}

/**
 * Saioa hasteko pantailako atzeko plano dekoratiboa marrazten duen Canvas osagaia.
 */
@Composable
private fun LoginBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Mint3, Color.Transparent),
                center = Offset(size.width * 0.02f, size.height * 0.03f),
                radius = size.width * 0.8f,
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.02f, size.height * 0.03f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Mint3.copy(alpha = 0.9f), Color.Transparent),
                center = Offset(-size.width * 0.1f, size.height * 0.98f),
                radius = size.width * 0.75f,
            ),
            radius = size.width * 0.75f,
            center = Offset(-size.width * 0.1f, size.height * 0.98f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Mint3.copy(alpha = 0.6f), Color.Transparent),
                center = Offset(size.width * 1.04f, size.height * 0.42f),
                radius = size.width * 0.45f,
            ),
            radius = size.width * 0.45f,
            center = Offset(size.width * 1.04f, size.height * 0.42f),
        )
    }
}

/**
 * AILO estiloa duen testu-eremu pertsonalizatua (Floating label babesarekin eta pasahitza erakusteko aukerarekin).
 */
@Composable
private fun AiloField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    example: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    isPassword: Boolean = false,
) {
    var visible by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val floating = focused || value.isNotEmpty()

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
        singleLine = true,
        textStyle = TextStyle(
            color = Ink,
            fontFamily = Manrope,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
        ),
        cursorBrush = SolidColor(Green800),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        visualTransformation = if (isPassword && !visible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(White)
                    .border(1.dp, if (focused) Green800 else Line, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (focused) Green800 else Muted,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f)) {
                    if (floating) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = label,
                                color = Muted,
                                fontFamily = Manrope,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                letterSpacing = 0.2.sp,
                            )
                            Spacer(Modifier.height(2.dp))
                            Box {
                                if (value.isEmpty()) {
                                    Text(
                                        text = example,
                                        color = MutedPale,
                                        fontFamily = Manrope,
                                        fontSize = 14.sp,
                                    )
                                }
                                innerTextField()
                            }
                        }
                    } else {
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = label,
                                    color = Muted,
                                    fontFamily = Manrope,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                )
                            }
                            innerTextField()
                        }
                    }
                }
                if (isPassword) {
                    Icon(
                        imageVector = if (visible) AiloIcons.EyeOff else AiloIcons.Eye,
                        contentDescription = if (visible) "Ezkutatu pasahitza" else "Erakutsi pasahitza",
                        tint = Muted,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { visible = !visible }
                            .padding(6.dp),
                    )
                }
            }
        },
    )
}

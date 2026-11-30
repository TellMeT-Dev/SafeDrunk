package com.example.safedrunk.view

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safedrunk.model.LockDuration
import com.example.safedrunk.ui.theme.SafeDrunkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import com.example.safedrunk.model.TrustedContact

@Composable
fun LockScreen(
    selectedDuration: LockDuration = LockDuration.H_1,
    onDurationSelected: (LockDuration) -> Unit = {},
    isBlockerEnabled: Boolean = true,
    onOpenAccessibilitySettings: () -> Unit = {},
    onActivateClick: () -> Unit = {},
    contact: TrustedContact = TrustedContact.DEFAULT,
    onChangeContact: () -> Unit = {},
    onViewRouteClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080B12))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Bloqueo inteligente",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Configura el tiempo y el método para liberar tu dispositivo.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(28.dp))
            Text(
                text = "Duración del bloqueo",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LockDuration.entries.forEach { option ->
                    val selected = option == selectedDuration
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color(0xFF00AEFF) else Color.White.copy(alpha = 0.08f))
                            .clickable { onDurationSelected(option) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Text(
                text = "MÉTODO DE DESBLOQUEO",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Ejercicio",
                    color = Color(0xFF00AEFF),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Seleccionado",
                    color = Color(0xFF00AEFF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Resuelve una operación matemática",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Patrón",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Elegir",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Dibuja tu patrón de seguridad",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(28.dp))
            if (!isBlockerEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFF9800).copy(alpha = 0.12f))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Falta un permiso",
                        color = Color(0xFFFF9800),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Para bloquear otras aplicaciones, activa el servicio de accesibilidad de SafeDrunk en Ajustes.",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Abrir ajustes de accesibilidad",
                        color = Color(0xFF00AEFF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onOpenAccessibilitySettings)
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .alpha(if (isBlockerEnabled) 1f else 0.4f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF00AEFF))
                    .clickable(enabled = isBlockerEnabled, onClick = onActivateClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Activar bloqueo",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Ubicación compartida con ${contact.name}",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Contacto de confianza · ${contact.phone}",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )

            Spacer(Modifier.height(10.dp))
            Text(text="cambiar contacto",
                color = Color(0xFF00AEFF),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier= Modifier.clickable(onClick = onChangeContact))

            Spacer(Modifier.height(8.dp))
            Text(text = "ver ultimo recorrido",
                color = Color(0xFF00AEFF),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onViewRouteClick))

            Spacer(Modifier.height(24.dp))

        }
    }
}

@Preview(
    name = "LockScreen",
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFF080B12
)
@Composable
fun LockScreenPreview() {
    SafeDrunkTheme(darkTheme = true, dynamicColor = false) {
        LockScreen()
    }
}

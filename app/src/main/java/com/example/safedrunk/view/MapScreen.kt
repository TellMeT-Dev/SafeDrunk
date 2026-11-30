package com.example.safedrunk.view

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safedrunk.ui.theme.SafeDrunkTheme
import com.example.safedrunk.viewmodel.PositionRow

private val previewPositions = listOf(
    PositionRow(1, "19.4326, -99.1332", "14:30"),
    PositionRow(2, "19.4331, -99.1327", "14:35"),
    PositionRow(3, "19.4339, -99.1318", "14:40"),
    PositionRow(4, "19.4345, -99.1309", "14:45"),
    PositionRow(5, "19.4352, -99.1301", "14:50"),
    PositionRow(6, "19.4358, -99.1294", "14:55")
)

@Composable
fun MapScreen(
    periodText: String = "Hoy, 14:30 - 14:55",
    distanceText: String = "2.4 km",
    durationText: String = "25 min",
    pointCount: Int = previewPositions.size,
    positions: List<PositionRow> = previewPositions,
    onLoadSampleClick: () -> Unit = {},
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
                text = "Recorrido",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = periodText,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 14.sp
            )

            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mapa del recorrido",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                listOf(
                    distanceText to "Distancia",
                    durationText to "Duración",
                    pointCount.toString() to "Puntos"
                ).forEach { (value, label) ->
                    Column {
                        Text(
                            text = value,
                            color = Color(0xFF00AEFF),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = label,
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Text(
                text = "REGISTRO DE POSICIONES",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.height(14.dp))

            if (positions.isEmpty()) {
                Text(
                    text = "Todavía no hay posiciones enviadas. Aparecerán aquí durante el próximo bloqueo.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Recorrido de ejemplo",
                    color = Color(0xFF00AEFF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onLoadSampleClick)
                )
            } else {
                positions.forEach { position ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Posición ${position.number}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = position.time,
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${position.coordinates} · enviada",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(
    name = "MapScreen",
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFF080B12
)
@Composable
fun MapScreenPreview() {
    SafeDrunkTheme(darkTheme = true, dynamicColor = false) {
        MapScreen()
    }
}
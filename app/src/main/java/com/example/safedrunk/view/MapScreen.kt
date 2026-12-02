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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safedrunk.R
import com.example.safedrunk.ui.theme.SafeDrunkTheme
import com.example.safedrunk.viewmodel.MapPoint
import com.example.safedrunk.viewmodel.PositionRow
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

@Composable
fun MapScreen(
    periodText: String,
    distanceText: String,
    durationText: String,
    pointCount: Int,
    positions: List<PositionRow>,
    mapPoints: List<MapPoint>,
    center: LatLng?,
    onLoadSampleClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080B12))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.map_title),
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
        MapContainer(
            mapPoints = mapPoints,
            center = center
        )

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            listOf(
                distanceText to stringResource(R.string.map_stat_distance),
                durationText to stringResource(R.string.map_stat_duration),
                pointCount.toString() to stringResource(R.string.map_stat_points)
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
            text = stringResource(R.string.map_positions_title),
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(14.dp))

        if (positions.isEmpty()) {
            Text(
                text = stringResource(R.string.map_empty),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.map_load_sample),
                color = Color(0xFF00AEFF),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onLoadSampleClick)
            )
        } else {
            positions.forEach { position ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.map_position_number, position.number),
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
                    text = stringResource(R.string.map_position_coordinates, position.coordinates),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(14.dp))
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun MapContainer(
    mapPoints: List<MapPoint>,
    center: LatLng?
) {
    val fallbackCenter = remember { LatLng(19.4326, -99.1332) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(center ?: fallbackCenter, 15f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        if (mapPoints.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF11151F)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.map_placeholder),
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 14.sp
                )
            }
        } else {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = true)
            ) {
                Polyline(
                    points = mapPoints.map { it.position },
                    color = Color(0xFF00AEFF),
                    width = 8f
                )
                mapPoints.forEach { point ->
                    Marker(
                        state = rememberMarkerState(position = point.position),
                        title = stringResource(R.string.map_position_number, point.number),
                        snippet = point.timeText
                    )
                }
            }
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
        MapScreen(
            periodText = "Hoy, 14:30 - 14:55",
            distanceText = "2.4 km",
            durationText = "25 min",
            pointCount = 6,
            positions = listOf(
                PositionRow(1, "19.4326, -99.1332", "14:30"),
                PositionRow(2, "19.4331, -99.1327", "14:35")
            ),
            mapPoints = listOf(
                MapPoint(1, LatLng(19.4326, -99.1332), "14:30"),
                MapPoint(2, LatLng(19.4331, -99.1327), "14:35")
            ),
            center = LatLng(19.4326, -99.1332)
        )
    }
}

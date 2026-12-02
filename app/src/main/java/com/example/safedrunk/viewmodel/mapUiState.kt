package com.example.safedrunk.viewmodel

import com.example.safedrunk.model.Route
import com.google.android.gms.maps.model.LatLng
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class PositionRow(
    val number: Int,
    val coordinates: String,
    val time: String
)

data class MapPoint(
    val number: Int,
    val position: LatLng,
    val timeText: String
)

data class mapUiState (val route: Route = Route()){
    val isEmpty: Boolean get() = route.isEmpty
    val pointCount: Int get() = route.points.size
    val distanceText: String
        get() {
            val meters = route.distanceMeters
            return if (meters < 1000) "${meters.roundToInt()} m" else "%.1f km".format(meters / 1000)
        }

    val durationText: String
        get() {
            val minutes = route.durationMillis / 60_000L
            return if (minutes >= 60) "%d h %02d min".format(minutes / 60, minutes % 60) else "$minutes min"
        }

    val periodText: String
        get() {
            if (route.isEmpty) return "Sin recorrido"
            val start = route.points.first().timeMillis
            val end = route.points.last().timeMillis
            val hours = SimpleDateFormat("HH:mm", Locale.getDefault())
            val day = if (isToday(start)) "Hoy" else SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(start))
            return "$day, ${hours.format(Date(start))} - ${hours.format(Date(end))}"
        }

    val positions: List<PositionRow>
        get() {
            val hours = SimpleDateFormat("HH:mm", Locale.getDefault())
            return route.points.mapIndexed { index, point ->
                PositionRow(
                    number = index + 1,
                    coordinates = String.format(Locale.US, "%.4f, %.4f", point.latitude, point.longitude),
                    time = hours.format(Date(point.timeMillis))
                )
            }
        }

    val mapPoints: List<MapPoint>
        get() {
            val hours = SimpleDateFormat("HH:mm", Locale.getDefault())
            return route.points.mapIndexed { index, point ->
                MapPoint(
                    number = index + 1,
                    position = LatLng(point.latitude, point.longitude),
                    timeText = hours.format(Date(point.timeMillis))
                )
            }
        }

    val center: LatLng?
        get() = mapPoints.firstOrNull()?.position

    private fun isToday(timeMillis: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = timeMillis }
        val b = Calendar.getInstance()
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
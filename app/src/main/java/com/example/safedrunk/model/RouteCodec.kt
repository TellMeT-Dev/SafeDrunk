package com.example.safedrunk.model


object RouteCodec {

    fun encode(route: Route): String =
        route.points.joinToString(";") { "${it.latitude},${it.longitude},${it.timeMillis}" }

    fun decode(raw: String?): Route {
        if (raw.isNullOrBlank()) return Route()
        val points = raw.split(';').mapNotNull { item ->
            val parts = item.split(',')
            if (parts.size != 3) return@mapNotNull null
            val lat = parts[0].toDoubleOrNull() ?: return@mapNotNull null
            val lng = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            val time = parts[2].toLongOrNull() ?: return@mapNotNull null
            RoutePoint(lat, lng, time)
        }
        return Route(points)
    }
}

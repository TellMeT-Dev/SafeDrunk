package com.example.safedrunk.model

data class Route(val points: List<RoutePoint> = emptyList()) {

    val isEmpty: Boolean get() = points.isEmpty()

    val distanceMeters: Double
        get() = points.zipWithNext().sumOf { (a, b) ->
            geoMath.distanceMeters(a.latitude, a.longitude, b.latitude, b.longitude)
        }

    val durationMillis: Long
        get() = if (points.size < 2) 0L else points.last().timeMillis - points.first().timeMillis

    operator fun plus(point: RoutePoint): Route = Route(points + point)

    companion object {

        fun sample(now: Long): Route {
            val coordinates = listOf(
                19.4326 to -99.1332,
                19.4331 to -99.1327,
                19.4339 to -99.1318,
                19.4345 to -99.1309,
                19.4352 to -99.1301,
                19.4358 to -99.1294
            )
            val stepMillis = 5 * 60_000L
            return Route(
                coordinates.mapIndexed { index, (lat, lng) ->
                    RoutePoint(lat, lng, now - (coordinates.lastIndex - index) * stepMillis)
                }
            )
        }
    }
}

package com.example.safedrunk

import com.example.safedrunk.model.geoMath
import com.example.safedrunk.model.Route
import com.example.safedrunk.model.RouteCodec
import com.example.safedrunk.model.RoutePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteTest {

    @Test
    fun `un grado de longitud en el ecuador son unos 111 km`() {
        val meters = geoMath.distanceMeters(0.0, 0.0, 0.0, 1.0)
        assertEquals(111_195.0, meters, 100.0)
    }

    @Test
    fun `la distancia entre el mismo punto es cero`() {
        assertEquals(0.0, geoMath.distanceMeters(4.7110, -74.0721, 4.7110, -74.0721), 0.001)
    }

    @Test
    fun `un recorrido vacio o de un punto no tiene distancia ni duracion`() {
        assertTrue(Route().isEmpty)
        assertEquals(0.0, Route().distanceMeters, 0.0)
        val single = Route(listOf(RoutePoint(1.0, 1.0, 1_000L)))
        assertEquals(0.0, single.distanceMeters, 0.0)
        assertEquals(0L, single.durationMillis)
    }

    @Test
    fun `la duracion va de la primera a la ultima posicion`() {
        val route = Route(
            listOf(
                RoutePoint(0.0, 0.0, 1_000L),
                RoutePoint(0.0, 0.1, 61_000L),
                RoutePoint(0.0, 0.2, 301_000L)
            )
        )
        assertEquals(300_000L, route.durationMillis)
    }

    @Test
    fun `el recorrido de ejemplo tiene 6 posiciones y termina en la hora indicada`() {
        val sample = Route.sample(now = 1_000_000L)
        assertEquals(6, sample.points.size)
        assertEquals(1_000_000L, sample.points.last().timeMillis)
        assertEquals(25 * 60_000L, sample.durationMillis)
    }

    @Test
    fun `codificar y decodificar devuelve el mismo recorrido`() {
        val route = Route.sample(now = 5_000_000L)
        assertEquals(route, RouteCodec.decode(RouteCodec.encode(route)))
    }

    @Test
    fun `decodificar ignora datos danados sin fallar`() {
        assertTrue(RouteCodec.decode(null).isEmpty)
        assertTrue(RouteCodec.decode("").isEmpty)
        val decoded = RouteCodec.decode("1.5,2.5,100;basura;3.5,x,200;4.5,5.5,300")
        assertEquals(2, decoded.points.size)
    }
}

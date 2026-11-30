package com.example.safedrunk.model

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


class RouteRepository private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _route = MutableStateFlow(RouteCodec.decode(prefs.getString(KEY_ROUTE, null)))
    val route: StateFlow<Route> = _route.asStateFlow()

    @Synchronized
    fun addPoint(point: RoutePoint) {
        save(_route.value + point)
    }

    @Synchronized
    fun replace(route: Route) {
        save(route)
    }

    @Synchronized
    fun clear() {
        save(Route())
    }

    private fun save(route: Route) {
        prefs.edit().putString(KEY_ROUTE, RouteCodec.encode(route)).apply()
        _route.value = route
    }

    companion object {
        private const val PREFS_NAME = "route"
        private const val KEY_ROUTE = "points"

        @Volatile
        private var instance: RouteRepository? = null

        fun get(context: Context): RouteRepository =
            instance ?: synchronized(this) {
                instance ?: RouteRepository(context.applicationContext).also { instance = it }
            }
    }
}

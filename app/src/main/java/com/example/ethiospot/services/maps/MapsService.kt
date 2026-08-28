package com.example.ethiospot.services.maps

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.gms.maps.model.LatLng
import kotlin.math.*

/**
 * Supporting Maps Service for coordinates, distance calculation, and external routing.
 * Note: Maps is a supporting feature for discovery.
 */
object MapsService {
    // Default fallback center: Addis Ababa, Ethiopia (Meskel Square)
    val DEFAULT_ETHIOPIA_LOCATION = LatLng(9.0105, 38.7612)

    /**
     * Calculate approximate distance in kilometers between two coordinates using Haversine formula
     */
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    /**
     * Format distance for display in kilometers or meters
     */
    fun formatDistance(km: Double): String {
        return if (km < 1.0) {
            "${(km * 1000).roundToInt()} m"
        } else {
            String.format("%.1f km", km)
        }
    }

    /**
     * Open external navigation app with coordinates or business query
     */
    fun openNavigationIntent(context: Context, latitude: Double, longitude: Double, label: String) {
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($label)")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        mapIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        if (mapIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapIntent)
        }
    }
}

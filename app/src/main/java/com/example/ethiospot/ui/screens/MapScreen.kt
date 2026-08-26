package com.example.ethiospot.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ethiospot.BuildConfig
import com.example.ethiospot.data.model.Business
import com.example.ethiospot.data.model.CategoryItem
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.components.*
import com.example.ethiospot.ui.theme.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterItem
import com.google.maps.android.compose.*
import com.google.maps.android.compose.clustering.Clustering
import kotlinx.coroutines.launch
import kotlin.math.hypot

// Night Mode Google Map JSON Styling
private const val GOOGLE_MAPS_NIGHT_STYLE_JSON = """[
  {"elementType": "geometry", "stylers": [{"color": "#182635"}]},
  {"elementType": "labels.text.fill", "stylers": [{"color": "#9cb6cc"}]},
  {"elementType": "labels.text.stroke", "stylers": [{"color": "#111c27"}]},
  {"featureType": "administrative.country", "elementType": "geometry.stroke", "stylers": [{"color": "#334e68"}]},
  {"featureType": "administrative.province", "elementType": "geometry.stroke", "stylers": [{"color": "#334e68"}]},
  {"featureType": "administrative.locality", "elementType": "labels.text.fill", "stylers": [{"color": "#b8d5ec"}]},
  {"featureType": "poi", "elementType": "labels.text.fill", "stylers": [{"color": "#769bb8"}]},
  {"featureType": "poi.park", "elementType": "geometry.fill", "stylers": [{"color": "#0d3522"}]},
  {"featureType": "poi.park", "elementType": "labels.text.fill", "stylers": [{"color": "#63b58c"}]},
  {"featureType": "road", "elementType": "geometry", "stylers": [{"color": "#233b52"}]},
  {"featureType": "road", "elementType": "labels.text.fill", "stylers": [{"color": "#8fa8c0"}]},
  {"featureType": "road", "elementType": "geometry.stroke", "stylers": [{"color": "#152433"}]},
  {"featureType": "road.highway", "elementType": "geometry", "stylers": [{"color": "#2c4f70"}]},
  {"featureType": "road.highway", "elementType": "geometry.stroke", "stylers": [{"color": "#14222f"}]},
  {"featureType": "road.highway", "elementType": "labels.text.fill", "stylers": [{"color": "#f8cc66"}]},
  {"featureType": "transit", "elementType": "geometry", "stylers": [{"color": "#24374b"}]},
  {"featureType": "transit.station", "elementType": "labels.text.fill", "stylers": [{"color": "#d99757"}]},
  {"featureType": "water", "elementType": "geometry", "stylers": [{"color": "#0a131e"}]},
  {"featureType": "water", "elementType": "labels.text.fill", "stylers": [{"color": "#4b6f94"}]}
]"""

// Addis Ababa default coordinates (Meskel Square center)
private val ADDIS_ABABA_CENTER = LatLng(9.0105, 38.7612)

// Ethiopian District Landmarks for quick map jump
data class DistrictLandmark(val name: String, val latLng: LatLng, val zoom: Float = 14.5f)

private val DISTRICT_LANDMARKS = listOf(
    DistrictLandmark("All Addis", ADDIS_ABABA_CENTER, 12.0f),
    DistrictLandmark("Bole", LatLng(8.9950, 38.7880), 14.5f),
    DistrictLandmark("Kazanchis", LatLng(9.0170, 38.7720), 14.5f),
    DistrictLandmark("Piazza", LatLng(9.0350, 38.7520), 14.5f),
    DistrictLandmark("Sarbet", LatLng(8.9890, 38.7420), 14.5f),
    DistrictLandmark("Old Airport", LatLng(8.9780, 38.7350), 14.5f),
    DistrictLandmark("Merkato", LatLng(9.0300, 38.7300), 14.5f),
    DistrictLandmark("CMC / Summit", LatLng(9.0150, 38.8350), 14.0f),
    DistrictLandmark("Megenagna", LatLng(9.0200, 38.8020), 14.5f),
    DistrictLandmark("Gerji", LatLng(9.0010, 38.8150), 14.5f),
    DistrictLandmark("Hawassa", LatLng(7.0504, 38.4955), 13.5f),
    DistrictLandmark("Bahir Dar", LatLng(11.5742, 37.3614), 13.5f)
)

/**
 * Returns marker hue based on business category.
 */
private fun getCategoryMarkerHue(categorySlug: String): Float {
    return when (categorySlug.lowercase()) {
        "food-dining", "restaurants" -> BitmapDescriptorFactory.HUE_GREEN
        "cafes-roasteries", "cafes" -> BitmapDescriptorFactory.HUE_ORANGE
        "hotels-lodging", "hotels" -> BitmapDescriptorFactory.HUE_YELLOW
        "culture-crafts", "crafts" -> BitmapDescriptorFactory.HUE_VIOLET
        "tech-coworking", "tech" -> BitmapDescriptorFactory.HUE_AZURE
        "nightlife-bars", "nightlife" -> BitmapDescriptorFactory.HUE_MAGENTA
        "shopping-markets", "shopping" -> BitmapDescriptorFactory.HUE_ROSE
        "health-wellness", "health" -> BitmapDescriptorFactory.HUE_RED
        "auto-transport", "transport" -> BitmapDescriptorFactory.HUE_CYAN
        else -> BitmapDescriptorFactory.HUE_GREEN
    }
}

private fun getCategoryColor(categorySlug: String): Color {
    return when (categorySlug.lowercase()) {
        "food-dining", "restaurants" -> Color(0xFF2E7D32)
        "cafes-roasteries", "cafes" -> Color(0xFFD35400)
        "hotels-lodging", "hotels" -> Color(0xFFF39C12)
        "culture-crafts", "crafts" -> Color(0xFF8E44AD)
        "tech-coworking", "tech" -> Color(0xFF2980B9)
        "nightlife-bars", "nightlife" -> Color(0xFFC0392B)
        "shopping-markets", "shopping" -> Color(0xFFE91E63)
        "health-wellness", "health" -> Color(0xFF16A085)
        "auto-transport", "transport" -> Color(0xFF34495E)
        else -> BrandGreen
    }
}

// Helper: Distance calculation (Haversine formula)
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0 // Earth radius in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return r * c
}

@Composable
fun MapScreen(
    businesses: List<Business>,
    categories: List<CategoryItem>,
    savedIds: Set<String>,
    onToggleSave: (String) -> Unit,
    onSelectBusiness: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isMapsKeyConfigured = remember {
        BuildConfig.MAPS_API_KEY.isNotBlank() && BuildConfig.MAPS_API_KEY != "null"
    }

    val isDarkMode by EthioSpotRepository.isDarkMode.collectAsState()
    var isVectorMode by remember { mutableStateOf(!isMapsKeyConfigured) }
    var selectedCategory by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedBusinessId by remember { mutableStateOf<String?>(businesses.firstOrNull()?.id) }
    var isSearchActive by remember { mutableStateOf(false) }

    // Map configuration
    var mapType by remember { mutableStateOf(MapType.NORMAL) }
    var showDistrictsBar by remember { mutableStateOf(true) }

    // Sync business locations from Supabase database
    LaunchedEffect(Unit) {
        EthioSpotRepository.fetchAndSyncAllBusinessesFromSupabase()
    }

    // User Location & Permission State
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }

    // Vector Map pan & zoom state
    var vectorScale by remember { mutableFloatStateOf(1.1f) }
    var vectorOffset by remember { mutableStateOf(Offset.Zero) }

    // Lat/Lng boundary approximation for Addis Ababa
    val minLat = 8.930
    val maxLat = 9.060
    val minLng = 38.700
    val maxLng = 38.840

    // Filter businesses based on category and search query
    val filteredBusinesses = remember(businesses, selectedCategory, searchQuery) {
        businesses.filter { biz ->
            val matchesCategory = selectedCategory.isBlank() || biz.categorySlug == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                    biz.name.contains(searchQuery, ignoreCase = true) ||
                    biz.category.contains(searchQuery, ignoreCase = true) ||
                    biz.city.contains(searchQuery, ignoreCase = true) ||
                    (biz.subCity?.contains(searchQuery, ignoreCase = true) == true) ||
                    (biz.neighborhood?.contains(searchQuery, ignoreCase = true) == true) ||
                    biz.tags.any { it.contains(searchQuery, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    // Proximity filter state
    var showOnlyNearMe by remember { mutableStateOf(false) }

    // Final businesses displayed on map, including proximity filter
    val displayedBusinesses = remember(filteredBusinesses, showOnlyNearMe, userLocation) {
        if (showOnlyNearMe && userLocation != null) {
            filteredBusinesses.filter { biz ->
                val dist = calculateDistance(userLocation!!.latitude, userLocation!!.longitude, biz.lat, biz.lng)
                dist <= 5.0
            }
        } else {
            filteredBusinesses
        }
    }

    val selectedBusiness = remember(businesses, selectedBusinessId) {
        businesses.find { it.id == selectedBusinessId }
    }

    // Google Maps Camera Position State
    val initialCameraPosition = remember {
        val first = businesses.firstOrNull()
        if (first != null && first.lat != 0.0 && first.lng != 0.0) {
            CameraPosition.fromLatLngZoom(LatLng(first.lat, first.lng), 13f)
        } else {
            CameraPosition.fromLatLngZoom(ADDIS_ABABA_CENTER, 12.5f)
        }
    }
    val cameraPositionState = rememberCameraPositionState {
        position = initialCameraPosition
    }

    val mapUiSettings = remember {
        MapUiSettings(
            zoomControlsEnabled = false,
            compassEnabled = true,
            myLocationButtonEnabled = false,
            mapToolbarEnabled = true,
            rotationGesturesEnabled = true,
            scrollGesturesEnabled = true,
            tiltGesturesEnabled = true,
            zoomGesturesEnabled = true
        )
    }

    val mapProperties = remember(mapType, hasLocationPermission, isDarkMode) {
        MapProperties(
            mapType = mapType,
            isMyLocationEnabled = hasLocationPermission,
            isBuildingEnabled = true,
            isTrafficEnabled = false,
            mapStyleOptions = if (isDarkMode && mapType == MapType.NORMAL) {
                MapStyleOptions(GOOGLE_MAPS_NIGHT_STYLE_JSON)
            } else {
                null
            }
        )
    }

    // Center on user location logic
    val centerOnUserLocation: () -> Unit = {
        val fineCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineCheck || coarseCheck) {
            hasLocationPermission = true
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                if (locationManager == null) {
                    Toast.makeText(context, "Location service unavailable", Toast.LENGTH_SHORT).show()
                } else {
                    var bestLocation: Location? = null
                    val providers = listOf(
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    )

                    for (provider in providers) {
                        try {
                            if (locationManager.isProviderEnabled(provider)) {
                                val loc = locationManager.getLastKnownLocation(provider)
                                if (loc != null && (bestLocation == null || loc.accuracy < (bestLocation?.accuracy ?: Float.MAX_VALUE))) {
                                    bestLocation = loc
                                }
                            }
                        } catch (_: SecurityException) {}
                    }

                    if (bestLocation != null) {
                        val userLatLng = LatLng(bestLocation.latitude, bestLocation.longitude)
                        userLocation = userLatLng
                        if (!isVectorMode) {
                            coroutineScope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(userLatLng, 16f),
                                    600
                                )
                            }
                        } else {
                            val normX = ((userLatLng.longitude - minLng) / (maxLng - minLng)).toFloat().coerceIn(0f, 1f)
                            val normY = (1f - ((userLatLng.latitude - minLat) / (maxLat - minLat))).toFloat().coerceIn(0f, 1f)
                            vectorScale = 1.6f
                            vectorOffset = Offset(
                                -(normX - 0.5f) * 600f,
                                -(normY - 0.5f) * 600f
                            )
                        }
                        Toast.makeText(context, "Centered on your current location", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Acquiring GPS coordinates...", Toast.LENGTH_SHORT).show()
                        try {
                            val listener = object : LocationListener {
                                override fun onLocationChanged(location: Location) {
                                    val userLatLng = LatLng(location.latitude, location.longitude)
                                    userLocation = userLatLng
                                    if (!isVectorMode) {
                                        coroutineScope.launch {
                                            cameraPositionState.animate(
                                                CameraUpdateFactory.newLatLngZoom(userLatLng, 16f),
                                                600
                                            )
                                        }
                                    } else {
                                        val normX = ((userLatLng.longitude - minLng) / (maxLng - minLng)).toFloat().coerceIn(0f, 1f)
                                        val normY = (1f - ((userLatLng.latitude - minLat) / (maxLat - minLat))).toFloat().coerceIn(0f, 1f)
                                        vectorScale = 1.6f
                                        vectorOffset = Offset(
                                            -(normX - 0.5f) * 600f,
                                            -(normY - 0.5f) * 600f
                                        )
                                    }
                                    locationManager.removeUpdates(this)
                                    Toast.makeText(context, "Centered on your location", Toast.LENGTH_SHORT).show()
                                }
                                @Deprecated("Deprecated in Java")
                                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                                override fun onProviderEnabled(provider: String) {}
                                override fun onProviderDisabled(provider: String) {}
                            }
                            val provider = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
                            locationManager.requestSingleUpdate(provider, listener, null)
                        } catch (_: Exception) {
                            if (!isVectorMode) {
                                coroutineScope.launch {
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newLatLngZoom(ADDIS_ABABA_CENTER, 14f),
                                        600
                                    )
                                }
                            }
                            Toast.makeText(context, "GPS signal not ready yet", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Unable to get location", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Permission launcher for Location request
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            hasLocationPermission = true
            Toast.makeText(context, "Location permission granted", Toast.LENGTH_SHORT).show()
            centerOnUserLocation()
        } else {
            hasLocationPermission = false
            Toast.makeText(context, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    // Function to animate to a business
    fun focusOnBusiness(business: Business) {
        selectedBusinessId = business.id
        if (!isVectorMode) {
            coroutineScope.launch {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(business.lat, business.lng),
                        15.5f
                    ),
                    600
                )
            }
        }
    }

    val vectorTransformState = rememberTransformableState { zoomChange, offsetChange, _ ->
        vectorScale = (vectorScale * zoomChange).coerceIn(0.7f, 4.0f)
        vectorOffset += offsetChange
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("map_screen_container")
    ) {
        if (!isVectorMode && isMapsKeyConfigured) {
            // GOOGLE MAP VIEW WITH HIGH-PERFORMANCE DENSITY CLUSTERING
            val clusterItems = remember(displayedBusinesses, selectedBusinessId) {
                displayedBusinesses.map { biz ->
                    BusinessClusterItem(
                        business = biz,
                        isSelected = biz.id == selectedBusinessId
                    )
                }
            }

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = mapProperties,
                uiSettings = mapUiSettings,
                onMapClick = {
                    selectedBusinessId = null
                    isSearchActive = false
                }
            ) {
                // Density Clustering for optimal map readability & smooth rendering
                Clustering<BusinessClusterItem>(
                    items = clusterItems,
                    onClusterClick = { cluster ->
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(
                                    cluster.position,
                                    cameraPositionState.position.zoom + 2.2f
                                ),
                                350
                            )
                        }
                        true
                    },
                    onClusterItemClick = { item ->
                        focusOnBusiness(item.business)
                        false
                    },
                    onClusterItemInfoWindowClick = { item ->
                        onSelectBusiness(item.business.id)
                    },
                    clusterContent = { cluster ->
                        MapClusterBadge(count = cluster.size)
                    },
                    clusterItemContent = { item ->
                        MapCustomMarkerPin(
                            business = item.business,
                            isSelected = item.isSelected
                        )
                    }
                )
            }
        } else {
            // INTERACTIVE VECTOR RADAR MAP CANVAS WITH SMART PROXIMITY CLUSTERING
            val vectorClusters = remember(displayedBusinesses, vectorScale) {
                clusterBusinessesForVector(displayedBusinesses, vectorScale)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDarkMode) Color(0xFF0D1826) else Color(0xFFEAF0EB))
                    .transformable(state = vectorTransformState)
                    .pointerInput(vectorClusters, vectorScale, vectorOffset) {
                        detectTapGestures { tapOffset ->
                            val width = size.width
                            val height = size.height

                            var clickedCluster: VectorSpotCluster? = null
                            var minDistance = Float.MAX_VALUE

                            vectorClusters.forEach { cluster ->
                                val normX = ((cluster.centerLng - minLng) / (maxLng - minLng)).toFloat()
                                val normY = (1f - ((cluster.centerLat - minLat) / (maxLat - minLat))).toFloat()

                                val screenX = (normX * width * vectorScale) + vectorOffset.x + (width * (1f - vectorScale) / 2f)
                                val screenY = (normY * height * vectorScale) + vectorOffset.y + (height * (1f - vectorScale) / 2f)

                                val thresholdPx = if (cluster.isCluster) 52.dp.toPx() else 42.dp.toPx()
                                val dist = hypot(tapOffset.x - screenX, tapOffset.y - screenY)
                                if (dist < thresholdPx && dist < minDistance) {
                                    minDistance = dist
                                    clickedCluster = cluster
                                }
                            }

                            clickedCluster?.let { cluster ->
                                if (cluster.isCluster) {
                                    // Smoothly zoom in on the tapped cluster
                                    val normX = ((cluster.centerLng - minLng) / (maxLng - minLng)).toFloat()
                                    val normY = (1f - ((cluster.centerLat - minLat) / (maxLat - minLat))).toFloat()
                                    val nextScale = (vectorScale * 1.85f).coerceAtMost(3.8f)
                                    vectorScale = nextScale
                                    vectorOffset = Offset(
                                        x = (0.5f - normX) * width * nextScale,
                                        y = (0.5f - normY) * height * nextScale
                                    )
                                } else {
                                    cluster.singleBusiness?.let { biz ->
                                        selectedBusinessId = biz.id
                                    }
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val highwayColor = if (isDarkMode) Color(0xFF28435C) else Color(0xFFC7D7CD)
                    val roadColor = if (isDarkMode) Color(0xFF1B2F42) else Color(0xFFD6E3DB)
                    val parkColor = if (isDarkMode) Color(0xFF0F3622) else Color(0xFFD3EAD7)

                    // Entoto Hill / Northern Green Zone
                    drawCircle(
                        color = parkColor,
                        center = Offset(w * 0.5f + vectorOffset.x, h * 0.1f * vectorScale + vectorOffset.y),
                        radius = 180.dp.toPx() * vectorScale
                    )

                    // Friendship Park / Africa Park
                    drawCircle(
                        color = parkColor,
                        center = Offset(w * 0.45f * vectorScale + vectorOffset.x, h * 0.42f * vectorScale + vectorOffset.y),
                        radius = 45.dp.toPx() * vectorScale
                    )

                    // Ring Road
                    val ringPath = Path().apply {
                        moveTo(w * 0.05f * vectorScale + vectorOffset.x, h * 0.25f * vectorScale + vectorOffset.y)
                        cubicTo(
                            w * 0.85f * vectorScale + vectorOffset.x, h * 0.15f * vectorScale + vectorOffset.y,
                            w * 0.95f * vectorScale + vectorOffset.x, h * 0.85f * vectorScale + vectorOffset.y,
                            w * 0.15f * vectorScale + vectorOffset.x, h * 0.85f * vectorScale + vectorOffset.y
                        )
                    }
                    drawPath(ringPath, highwayColor, style = Stroke(width = 8.dp.toPx() * vectorScale))

                    // Bole Road / Africa Avenue
                    val bolePath = Path().apply {
                        moveTo(w * 0.50f * vectorScale + vectorOffset.x, h * 0.45f * vectorScale + vectorOffset.y)
                        lineTo(w * 0.78f * vectorScale + vectorOffset.x, h * 0.78f * vectorScale + vectorOffset.y)
                    }
                    drawPath(bolePath, highwayColor, style = Stroke(width = 7.dp.toPx() * vectorScale))

                    // Churchill Avenue to Piazza
                    val churchillPath = Path().apply {
                        moveTo(w * 0.50f * vectorScale + vectorOffset.x, h * 0.45f * vectorScale + vectorOffset.y)
                        lineTo(w * 0.38f * vectorScale + vectorOffset.x, h * 0.28f * vectorScale + vectorOffset.y)
                    }
                    drawPath(churchillPath, highwayColor, style = Stroke(width = 6.dp.toPx() * vectorScale))

                    // Cross Arteries
                    drawLine(
                        color = roadColor,
                        start = Offset(w * 0.10f * vectorScale + vectorOffset.x, h * 0.50f * vectorScale + vectorOffset.y),
                        end = Offset(w * 0.90f * vectorScale + vectorOffset.x, h * 0.50f * vectorScale + vectorOffset.y),
                        strokeWidth = 4.dp.toPx() * vectorScale
                    )

                    // Draw Clustered or Individual Pins
                    vectorClusters.forEach { cluster ->
                        val normX = ((cluster.centerLng - minLng) / (maxLng - minLng)).toFloat()
                        val normY = (1f - ((cluster.centerLat - minLat) / (maxLat - minLat))).toFloat()

                        val pinX = (normX * w * vectorScale) + vectorOffset.x + (w * (1f - vectorScale) / 2f)
                        val pinY = (normY * h * vectorScale) + vectorOffset.y + (h * (1f - vectorScale) / 2f)

                        if (cluster.isCluster) {
                            // Draw Cluster Node for High Density Area
                            val count = cluster.businesses.size
                            val clusterRadius = if (count >= 10) 22.dp.toPx() else 18.dp.toPx()

                            // Shadow
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.30f),
                                radius = clusterRadius + 2.dp.toPx(),
                                center = Offset(pinX, pinY + 3.dp.toPx())
                            )
                            // Outer Emerald Body
                            drawCircle(
                                color = Color(0xFF1B5E20),
                                radius = clusterRadius,
                                center = Offset(pinX, pinY)
                            )
                            // White Rim Border
                            drawCircle(
                                color = Color.White,
                                radius = clusterRadius,
                                center = Offset(pinX, pinY),
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            // Inner Gold Core Indicator
                            drawCircle(
                                color = BrandGold,
                                radius = 5.5.dp.toPx(),
                                center = Offset(pinX, pinY)
                            )
                        } else {
                            val biz = cluster.businesses.first()
                            val isSelected = biz.id == selectedBusinessId
                            val categoryColor = getCategoryColor(biz.categorySlug)

                            // Outer Shadow
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.25f),
                                radius = if (isSelected) 18.dp.toPx() else 11.dp.toPx(),
                                center = Offset(pinX, pinY + 3.dp.toPx())
                            )

                            // Outer Halo
                            drawCircle(
                                color = if (isSelected) BrandGold else categoryColor,
                                radius = if (isSelected) 16.dp.toPx() else 10.dp.toPx(),
                                center = Offset(pinX, pinY)
                            )

                            // Inner Dot
                            drawCircle(
                                color = Color.White,
                                radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                                center = Offset(pinX, pinY)
                            )
                        }
                    }

                    // Draw User Location on Vector Canvas (if known)
                    userLocation?.let { uLoc ->
                        val normUserX = ((uLoc.longitude - minLng) / (maxLng - minLng)).toFloat().coerceIn(0f, 1f)
                        val normUserY = (1f - ((uLoc.latitude - minLat) / (maxLat - minLat))).toFloat().coerceIn(0f, 1f)
                        val uX = (normUserX * w * vectorScale) + vectorOffset.x + (w * (1f - vectorScale) / 2f)
                        val uY = (normUserY * h * vectorScale) + vectorOffset.y + (h * (1f - vectorScale) / 2f)

                        // Radar pulse ring
                        drawCircle(
                            color = Color(0xFF2196F3).copy(alpha = 0.25f),
                            radius = 22.dp.toPx() * vectorScale,
                            center = Offset(uX, uY)
                        )
                        // Blue Halo
                        drawCircle(
                            color = Color(0xFF1976D2),
                            radius = 10.dp.toPx(),
                            center = Offset(uX, uY)
                        )
                        // White Center
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = Offset(uX, uY)
                        )
                    }
                }
            }
        }

        // TOP OVERLAY: Search bar + Category Chips + District Jump Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 12.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Bar & Spot Counter Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = BrandGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        "Search ${filteredBusinesses.size} spots on map...",
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("map_search_input")
                            )
                        }

                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDarkMode) BrandGreenContainerDark else BrandGreenContainer,
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Text(
                                text = "${filteredBusinesses.size} pins",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDarkMode) OnBrandGreenContainerDark else BrandGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory.isEmpty(),
                        onClick = { selectedCategory = "" },
                        label = { Text("All Categories", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandGreen,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.shadow(2.dp, RoundedCornerShape(12.dp))
                    )
                }
                items(categories) { cat ->
                    val isCatSelected = selectedCategory == cat.slug
                    FilterChip(
                        selected = isCatSelected,
                        onClick = {
                            selectedCategory = if (isCatSelected) "" else cat.slug
                        },
                        label = { Text("${cat.icon} ${cat.name}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandGreen,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.shadow(2.dp, RoundedCornerShape(12.dp))
                    )
                }
            }

            // District Jump Chips (Bole, Kazanchis, Piazza, Sarbet, etc.)
            if (showDistrictsBar) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(DISTRICT_LANDMARKS) { district ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shadowElevation = 2.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.clickable {
                                if (!isVectorMode) {
                                    coroutineScope.launch {
                                        cameraPositionState.animate(
                                            CameraUpdateFactory.newLatLngZoom(district.latLng, district.zoom),
                                            700
                                        )
                                    }
                                } else {
                                    vectorScale = 1.3f
                                    vectorOffset = Offset.Zero
                                    Toast.makeText(context, "Navigated to ${district.name}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Filled.Place, contentDescription = null, tint = BrandGold, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = district.name,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // FLOATING MAP CONTROL ACTIONS (Dark Mode Toggle, Zoom, Recenter, Map Type Switcher)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Dark Mode / Night Map Quick Toggle FAB
            FloatingActionButton(
                onClick = {
                    EthioSpotRepository.toggleDarkMode()
                    val modeName = if (!isDarkMode) "Night Map & Dark Theme Activated" else "Day Map & Light Theme Activated"
                    Toast.makeText(context, modeName, Toast.LENGTH_SHORT).show()
                },
                shape = CircleShape,
                containerColor = if (isDarkMode) BrandGold else MaterialTheme.colorScheme.surface,
                contentColor = if (isDarkMode) Color(0xFF151C24) else BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_dark_mode_toggle_btn")
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = if (isDarkMode) "Switch to Day Map" else "Switch to Night Map"
                )
            }

            // Map Mode / Layer Switcher
            FloatingActionButton(
                onClick = {
                    if (isMapsKeyConfigured) {
                        mapType = when (mapType) {
                            MapType.NORMAL -> MapType.SATELLITE
                            MapType.SATELLITE -> MapType.HYBRID
                            MapType.HYBRID -> MapType.TERRAIN
                            else -> MapType.NORMAL
                        }
                        val typeName = when (mapType) {
                            MapType.NORMAL -> "Default Map"
                            MapType.SATELLITE -> "Satellite Imagery"
                            MapType.HYBRID -> "Hybrid Satellite"
                            MapType.TERRAIN -> "Terrain Topo"
                            else -> "Map"
                        }
                        Toast.makeText(context, typeName, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Interactive Vector Map Active", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_type_switcher_btn")
            ) {
                Icon(Icons.Filled.Layers, contentDescription = "Switch Map Mode")
            }

            // Near Me Toggle FAB
            FloatingActionButton(
                onClick = {
                    if (userLocation == null) {
                        if (hasLocationPermission) {
                            centerOnUserLocation()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    } else {
                        showOnlyNearMe = !showOnlyNearMe
                        Toast.makeText(context, if (showOnlyNearMe) "Showing businesses within 5km" else "Showing all businesses", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = CircleShape,
                containerColor = if (showOnlyNearMe) BrandGold else MaterialTheme.colorScheme.surface,
                contentColor = if (showOnlyNearMe) Color(0xFF151C24) else BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_near_me_toggle_btn")
            ) {
                Icon(Icons.Filled.LocationSearching, contentDescription = "Show businesses near me")
            }

            // Map Mode / Layer Switcher
            FloatingActionButton(
                onClick = {
                    if (isMapsKeyConfigured) {
                        mapType = when (mapType) {
                            MapType.NORMAL -> MapType.SATELLITE
                            MapType.SATELLITE -> MapType.HYBRID
                            MapType.HYBRID -> MapType.TERRAIN
                            else -> MapType.NORMAL
                        }
                        val typeName = when (mapType) {
                            MapType.NORMAL -> "Default Map"
                            MapType.SATELLITE -> "Satellite Imagery"
                            MapType.HYBRID -> "Hybrid Satellite"
                            MapType.TERRAIN -> "Terrain Topo"
                            else -> "Map"
                        }
                        Toast.makeText(context, typeName, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Interactive Vector Map Active", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_layer_toggle_btn")
            ) {
                Icon(
                    when (mapType) {
                        MapType.SATELLITE, MapType.HYBRID -> Icons.Filled.SatelliteAlt
                        MapType.TERRAIN -> Icons.Filled.Terrain
                        else -> Icons.Filled.Layers
                    },
                    contentDescription = "Switch Map Mode"
                )
            }

            // Zoom In Button
            FloatingActionButton(
                onClick = {
                    if (!isVectorMode) {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.zoomIn(), 300)
                        }
                    } else {
                        vectorScale = (vectorScale * 1.3f).coerceAtMost(4f)
                    }
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_zoom_in_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Zoom in")
            }

            // Zoom Out Button
            FloatingActionButton(
                onClick = {
                    if (!isVectorMode) {
                        coroutineScope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.zoomOut(), 300)
                        }
                    } else {
                        vectorScale = (vectorScale / 1.3f).coerceAtLeast(0.7f)
                    }
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_zoom_out_btn")
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Zoom out")
            }

            // My Location Button (Requests permissions and centers camera on user coordinates)
            FloatingActionButton(
                onClick = {
                    if (hasLocationPermission) {
                        centerOnUserLocation()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                shape = CircleShape,
                containerColor = if (hasLocationPermission) BrandGreen else MaterialTheme.colorScheme.surface,
                contentColor = if (hasLocationPermission) Color.White else BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_my_location_btn")
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = "My Location")
            }

            // Recenter to Addis Ababa Center
            FloatingActionButton(
                onClick = {
                    if (!isVectorMode) {
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(ADDIS_ABABA_CENTER, 12.5f),
                                600
                            )
                        }
                    } else {
                        vectorScale = 1.1f
                        vectorOffset = Offset.Zero
                    }
                    Toast.makeText(context, "Centered on Addis Ababa", Toast.LENGTH_SHORT).show()
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandGreen,
                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                modifier = Modifier.size(44.dp).testTag("map_recenter_btn")
            ) {
                Icon(Icons.Filled.LocationCity, contentDescription = "Center on Addis Ababa")
            }
        }

        // BOTTOM SHEET THAT SLIDES UP WHEN A MAP MARKER IS CLICKED
        selectedBusiness?.let { biz ->
            BusinessMapBottomSheet(
                business = biz,
                isSaved = savedIds.contains(biz.id),
                onToggleSave = { onToggleSave(biz.id) },
                onViewDetails = { onSelectBusiness(biz.id) },
                onOpenInMaps = {
                    launchGoogleMapsDirections(context, biz.lat, biz.lng, biz.name)
                },
                onDismiss = {
                    selectedBusinessId = null
                }
            )
        }
    }
}

/**
 * Helper to launch Google Maps Turn-by-Turn Directions or geo location intent.
 */
fun launchGoogleMapsDirections(context: Context, lat: Double, lng: Double, label: String) {
    try {
        val encodedLabel = Uri.encode(label)
        val uri = Uri.parse("google.navigation:q=$lat,$lng&mode=d")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            // Fallback to generic geo / browser maps uri
            val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng&destination_place_id=$encodedLabel")
            val fallbackIntent = Intent(Intent.ACTION_VIEW, webUri)
            context.startActivity(fallbackIntent)
        }
    } catch (e: Exception) {
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($label)")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
        try {
            context.startActivity(geoIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open Google Maps", Toast.LENGTH_SHORT).show()
        }
    }
}


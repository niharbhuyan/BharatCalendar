package com.example.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.holidays.IndianState
import com.example.data.holidays.LocationDetectionResult
import com.example.data.holidays.LocationStateDetector
import com.example.data.holidays.PanchangInfo
import com.example.data.local.GuestCalendarStore
import com.example.data.panchang.LocatedTempleSite
import com.example.data.panchang.TempleHeritageCategory
import com.example.data.panchang.TempleHeritageLocatorEngine
import com.example.data.panchang.TempleHeritageSite
import com.example.data.panchang.TempleNitiScheduleEngine
import com.example.data.panchang.TempleRegionFilter
import com.example.localization.IndianLanguage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * GPS-based Famous Temple & Heritage Site Locator featuring:
 * - Real runtime GPS coordinates (FusedLocationProviderClient) with Panchang city fallback
 * - Distance & compass bearing radar plot for 18 sacred Pan-India temples & UNESCO sites
 * - Annual festival schedules, live Niti status, official Live Darshan links, and Google Maps launch
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TempleHeritageLocatorCard(
    panchang: PanchangInfo,
    selectedState: IndianState,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { GuestCalendarStore(context) }
    val savedAnchor = remember(panchang.locationLabel, selectedState) { store.getSavedLocationAnchor() }

    var activeLat by rememberSaveable {
        mutableDoubleStateOf(savedAnchor?.latitude ?: panchang.latitude)
    }
    var activeLon by rememberSaveable {
        mutableDoubleStateOf(savedAnchor?.longitude ?: panchang.longitude)
    }
    var gpsSourceLabel by rememberSaveable {
        mutableStateOf(
            if (panchang.isGpsLocation) {
                "GPS · ${panchang.locationLabel}"
            } else {
                "City Anchor · ${panchang.locationLabel}"
            }
        )
    }
    var isLiveGpsActive by rememberSaveable { mutableStateOf(panchang.isGpsLocation) }
    var isLocating by remember { mutableStateOf(false) }

    var selectedCategoryName by rememberSaveable { mutableStateOf(TempleHeritageCategory.ALL.name) }
    var selectedRegionName by rememberSaveable { mutableStateOf(TempleRegionFilter.ALL.name) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showAllResults by rememberSaveable { mutableStateOf(false) }
    var expandedSiteId by rememberSaveable { mutableStateOf<String?>(null) }

    // Refresh temple Niti schedule each minute while visible
    var minuteTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            minuteTick++
        }
    }

    val liveNitiStatuses = remember(minuteTick) {
        TempleNitiScheduleEngine.computeLiveStatuses()
    }

    val selectedCategory = TempleHeritageCategory.entries.firstOrNull {
        it.name == selectedCategoryName
    } ?: TempleHeritageCategory.ALL
    val selectedRegion = TempleRegionFilter.entries.firstOrNull {
        it.name == selectedRegionName
    } ?: TempleRegionFilter.ALL

    val locatedSites = remember(
        activeLat,
        activeLon,
        selectedCategory,
        selectedRegion,
        searchQuery,
        liveNitiStatuses
    ) {
        TempleHeritageLocatorEngine.locateSites(
            userLat = activeLat,
            userLon = activeLon,
            category = selectedCategory,
            region = selectedRegion,
            query = searchQuery,
            sortNearestFirst = true,
            liveStatuses = liveNitiStatuses
        )
    }

    val visibleSites = remember(locatedSites, showAllResults, searchQuery) {
        if (showAllResults || searchQuery.isNotBlank()) locatedSites else locatedSites.take(5)
    }

    LaunchedEffect(locatedSites.firstOrNull()?.site?.id) {
        if (expandedSiteId == null || locatedSites.none { it.site.id == expandedSiteId }) {
            expandedSiteId = locatedSites.firstOrNull()?.site?.id
        }
    }

    val acquireLiveGps: () -> Unit = {
        scope.launch {
            isLocating = true
            val gpsResult = fetchCurrentDeviceLocation(context)
            if (gpsResult != null) {
                activeLat = gpsResult.first
                activeLon = gpsResult.second
                isLiveGpsActive = true
                val detected = LocationStateDetector(context).detectUserState()
                val label = when (detected) {
                    is LocationDetectionResult.DetectedInIndia ->
                        listOfNotNull(detected.locality, detected.state.displayName).joinToString(", ")
                    is LocationDetectionResult.OutsideIndia ->
                        listOfNotNull(detected.locality, detected.countryName).joinToString(", ")
                    is LocationDetectionResult.Unavailable ->
                        String.format("%.3f°, %.3f°", gpsResult.first, gpsResult.second)
                }.ifBlank { "Live GPS Fix" }
                gpsSourceLabel = "Live GPS · $label"
                Toast.makeText(context, "Temples sorted from $label", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    context,
                    "GPS unavailable right now — showing distances from ${panchang.locationLabel}.",
                    Toast.LENGTH_LONG
                ).show()
            }
            isLocating = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            acquireLiveGps()
        } else {
            Toast.makeText(
                context,
                "Location permission denied — using ${panchang.locationLabel} coordinates.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val onUseGpsClicked: () -> Unit = {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            acquireLiveGps()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val scheme = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("temple_heritage_locator_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = scheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = "Temple and Heritage Site Locator",
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Temple & Heritage GPS Locator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                        Text(
                            text = "Festival schedules, Live Darshan & Google Maps directions",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }

            // GPS Anchor Bar + Live GPS & Nearby Maps buttons
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isLiveGpsActive) {
                    scheme.primaryContainer.copy(alpha = 0.4f)
                } else {
                    scheme.surfaceContainerHigh
                },
                border = BorderStroke(
                    1.dp,
                    if (isLiveGpsActive) scheme.primary.copy(alpha = 0.45f) else scheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = if (isLiveGpsActive) scheme.primary else scheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = gpsSourceLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${
                                language.formatNumber(locatedSites.size, useNativeNumerals)
                            } sites",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onUseGpsClicked,
                            enabled = !isLocating,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("temple_locator_gps_button")
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Detect GPS Location",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isLocating) "Locating..." else "Update Live GPS",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                launchUriWithFallback(
                                    context = context,
                                    primaryUri = TempleHeritageLocatorEngine.googleMapsNearbyTemplesGeoUri(
                                        activeLat,
                                        activeLon
                                    ),
                                    fallbackUri = TempleHeritageLocatorEngine.googleMapsNearbyTemplesWebUrl(
                                        activeLat,
                                        activeLon
                                    )
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("temple_locator_nearby_maps_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "Search nearby temples on Google Maps",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Nearby on Maps", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Proximity Bearing Radar plotting top closest sites around user GPS
            if (locatedSites.isNotEmpty()) {
                TempleProximityRadarCard(
                    sites = locatedSites.take(8),
                    selectedSiteId = expandedSiteId,
                    onSelectSite = { expandedSiteId = it.site.id }
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("Search Kashi, Konark, Jyotirlinga, Rath Yatra…") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("temple_locator_search_input")
            )

            // Category Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TempleHeritageCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategoryName = cat.name },
                        label = { Text(cat.label, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("temple_cat_chip_${cat.id}")
                    )
                }
            }

            // Region Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TempleRegionFilter.entries.forEach { reg ->
                    FilterChip(
                        selected = selectedRegion == reg,
                        onClick = { selectedRegionName = reg.name },
                        label = { Text(reg.label, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("temple_region_chip_${reg.id}")
                    )
                }
            }

            if (visibleSites.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = scheme.surface
                ) {
                    Text(
                        text = "No temples or heritage sites match \"$searchQuery\". Try clearing the filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    visibleSites.forEach { located ->
                        TempleHeritageSiteItemCard(
                            located = located,
                            isExpanded = expandedSiteId == located.site.id,
                            onToggleExpand = {
                                expandedSiteId = if (expandedSiteId == located.site.id) null else located.site.id
                            },
                            onOpenMaps = {
                                launchUriWithFallback(
                                    context = context,
                                    primaryUri = TempleHeritageLocatorEngine.googleMapsGeoUri(located.site),
                                    fallbackUri = TempleHeritageLocatorEngine.googleMapsSearchUrl(located.site)
                                )
                            },
                            onOpenDirections = {
                                launchUriWithFallback(
                                    context = context,
                                    primaryUri = TempleHeritageLocatorEngine.googleMapsDirectionsUrl(located.site),
                                    fallbackUri = TempleHeritageLocatorEngine.googleMapsSearchUrl(located.site)
                                )
                            },
                            onOpenLiveDarshan = {
                                launchUriWithFallback(
                                    context = context,
                                    primaryUri = located.site.liveDarshanUrl,
                                    fallbackUri = located.site.liveDarshanUrl
                                )
                            }
                        )
                    }
                }

                if (locatedSites.size > 5 && searchQuery.isBlank()) {
                    OutlinedButton(
                        onClick = { showAllResults = !showAllResults },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("temple_show_all_button")
                    ) {
                        Text(
                            if (showAllResults) {
                                "Show Top 5 Nearest Sites"
                            } else {
                                "Show All ${locatedSites.size} Temples & Heritage Sites"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TempleProximityRadarCard(
    sites: List<LocatedTempleSite>,
    selectedSiteId: String?,
    onSelectSite: (LocatedTempleSite) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val maxDistance = (sites.maxOfOrNull { it.distanceKm } ?: 1000.0).coerceAtLeast(100.0)
    val nearest = sites.firstOrNull()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(92.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = (size.minDimension / 2f) - 8f
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                    drawCircle(
                        color = scheme.outlineVariant,
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                    drawCircle(
                        color = scheme.outlineVariant.copy(alpha = 0.65f),
                        radius = radius * 0.55f,
                        center = center,
                        style = Stroke(width = 1.2f, pathEffect = dashEffect)
                    )
                    drawLine(
                        color = scheme.outlineVariant.copy(alpha = 0.45f),
                        start = Offset(center.x, center.y - radius),
                        end = Offset(center.x, center.y + radius),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = scheme.outlineVariant.copy(alpha = 0.45f),
                        start = Offset(center.x - radius, center.y),
                        end = Offset(center.x + radius, center.y),
                        strokeWidth = 1f
                    )

                    sites.forEach { item ->
                        val normalized = (item.distanceKm / maxDistance).toFloat().coerceIn(0.18f, 0.94f)
                        val rad = (item.bearingDegrees - 90.0) * PI / 180.0
                        val dotPos = Offset(
                            x = center.x + (radius * normalized * cos(rad)).toFloat(),
                            y = center.y + (radius * normalized * sin(rad)).toFloat()
                        )
                        val isSelected = item.site.id == selectedSiteId
                        if (isSelected) {
                            drawLine(
                                color = scheme.primary.copy(alpha = 0.5f),
                                start = center,
                                end = dotPos,
                                strokeWidth = 2f
                            )
                        }
                        drawCircle(
                            color = if (isSelected) scheme.primary else scheme.tertiary.copy(alpha = 0.72f),
                            radius = if (isSelected) 6.5f else 4f,
                            center = dotPos
                        )
                    }

                    // User center marker
                    drawCircle(
                        color = scheme.secondary,
                        radius = 5f,
                        center = center
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "GPS Sacred Bearing Radar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )
                }
                if (nearest != null) {
                    Text(
                        text = "Nearest: ${nearest.site.name} (${nearest.formattedDistance} ${nearest.cardinalDirection})",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onSelectSite(nearest) }
                    )
                }
                Text(
                    text = "Tap any temple below to view festival schedule, live darshan & Maps route.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TempleHeritageSiteItemCard(
    located: LocatedTempleSite,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenDirections: () -> Unit,
    onOpenLiveDarshan: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val site = located.site

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = scheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) scheme.primary.copy(alpha = 0.55f) else scheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("temple_site_card_${site.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = scheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NearMe,
                                    contentDescription = null,
                                    tint = scheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${located.formattedDistance} · ${located.cardinalDirection}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.onPrimaryContainer
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = scheme.secondaryContainer
                        ) {
                            Text(
                                text = site.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        located.liveNitiStatus?.let { niti ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (niti.isDarshanOpenNow) {
                                    scheme.tertiaryContainer
                                } else {
                                    scheme.surfaceContainerHighest
                                }
                            ) {
                                Text(
                                    text = if (niti.isDarshanOpenNow) "Darshan Open" else "Pahuda / Break",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (niti.isDarshanOpenNow) {
                                        scheme.onTertiaryContainer
                                    } else {
                                        scheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = site.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "${site.nativeName} · ${site.cityState}",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse temple details" else "Expand temple details",
                    tint = scheme.onSurfaceVariant
                )
            }

            Text(
                text = "${site.presidingDeity} · ${site.architecturalHeritage}",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = scheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Darshan & Aarti Schedule",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.secondary
                            )
                            Text(
                                text = site.darshanTimings,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface
                            )
                            located.liveNitiStatus?.activeSlot?.let { slot ->
                                Text(
                                    text = "Live Niti (${located.liveNitiStatus.currentIstTimeLabel}): ${slot.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Annual Festival Schedules
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Event,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Major Festival Schedule",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface
                        )
                    }

                    site.festivalSchedules.forEach { fest ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = scheme.secondaryContainer.copy(alpha = 0.34f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = fest.festivalName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = fest.seasonLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = fest.significance,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Darshan Tip: ${fest.darshanAdvisory}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.tertiary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Google Maps & Live Darshan Actions (>=48dp touch targets)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenDirections,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("temple_directions_${site.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Directions,
                                contentDescription = "Google Maps Directions",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Directions")
                        }

                        FilledTonalButton(
                            onClick = onOpenMaps,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("temple_maps_${site.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "View on Google Maps",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Google Maps")
                        }

                        OutlinedButton(
                            onClick = onOpenLiveDarshan,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("temple_live_darshan_${site.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LiveTv,
                                contentDescription = "Open Live Darshan Portal",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Live Darshan")
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun fetchCurrentDeviceLocation(context: Context): Pair<Double, Double>? {
    val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
    val cts = CancellationTokenSource()
    val fresh = withTimeoutOrNull(7_000L) {
        try {
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
        } catch (_: Exception) {
            null
        }
    }
    cts.cancel()
    if (fresh != null) return fresh.latitude to fresh.longitude
    val last = try {
        client.lastLocation.await()
    } catch (_: Exception) {
        null
    }
    return last?.let { it.latitude to it.longitude }
}

private fun launchUriWithFallback(
    context: Context,
    primaryUri: String,
    fallbackUri: String
) {
    val primaryIntent = Intent(Intent.ACTION_VIEW, Uri.parse(primaryUri)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val launchedPrimary = runCatching {
        context.startActivity(primaryIntent)
        true
    }.getOrDefault(false)

    if (!launchedPrimary && fallbackUri != primaryUri) {
        val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUri)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launchedFallback = runCatching {
            context.startActivity(fallbackIntent)
            true
        }.getOrDefault(false)

        if (!launchedFallback) {
            Toast.makeText(
                context,
                "Install Google Maps or a browser to open this link.",
                Toast.LENGTH_SHORT
            ).show()
        }
    } else if (!launchedPrimary) {
        Toast.makeText(
            context,
            "No browser available to open Live Darshan.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

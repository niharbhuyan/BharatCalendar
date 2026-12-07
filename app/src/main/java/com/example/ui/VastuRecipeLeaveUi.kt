package com.example.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.holidays.IndianState
import com.example.data.panchang.DailyDishaShoolInfo
import com.example.data.panchang.FestivalPrasadRecipe
import com.example.data.panchang.FestivalPrasadRecipeEngine
import com.example.data.panchang.LongWeekendOpportunity
import com.example.data.panchang.PrasadRecipeCategory
import com.example.data.panchang.VastuDirection
import com.example.data.panchang.VastuDishaShoolEngine
import com.example.viewmodel.CalendarDate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HardwareVastuCompassSection(
    todayDishaShool: DailyDishaShoolInfo
) {
    val context = LocalContext.current
    var liveAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasHardwareCompass by remember { mutableStateOf(true) }
    var sensorLabel by remember { mutableStateOf("Waiting for compass sensor...") }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationVector == null && (accelerometer == null || magnetometer == null))) {
            hasHardwareCompass = false
            sensorLabel = "Hardware magnetometer unavailable on this device"
            onDispose { }
        } else {
            hasHardwareCompass = true
            sensorLabel = if (rotationVector != null) {
                "Live Rotation Vector Sensor"
            } else {
                "Live Accelerometer + Magnetometer"
            }
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMag = false
            val rotationMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    var computedAzimuth: Float? = null
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            computedAzimuth = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            for (i in 0..2) gravity[i] = 0.8f * gravity[i] + 0.2f * event.values[i]
                            hasGravity = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            for (i in 0..2) geomagnetic[i] = 0.8f * geomagnetic[i] + 0.2f * event.values[i]
                            hasMag = true
                        }
                    }
                    if (computedAzimuth == null && hasGravity && hasMag) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            computedAzimuth = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                        }
                    }
                    if (computedAzimuth != null) {
                        liveAzimuthDeg = computedAzimuth
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (rotationVector != null) {
                sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val activeDirection = remember(liveAzimuthDeg) {
        VastuDishaShoolEngine.directionForAzimuth(liveAzimuthDeg)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val errorColor = MaterialTheme.colorScheme.error
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Daily Disha Shool Banner (Auto-updated by selected date / midnight)
        Surface(
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("vastu_disha_shool_banner")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${todayDishaShool.weekdayName} · ${todayDishaShool.shoolTitle}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Traditional Remedy (Parihar): ${todayDishaShool.traditionalRemedy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Favorable Travel: ${todayDishaShool.favorableTravelDirections.joinToString(" · ") { it.englishName }}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Rotating 8-Direction Vastu Compass Dial
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth().testTag("vastu_compass_dial_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${liveAzimuthDeg.roundToInt()}° · ${activeDirection.vedicName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = sensorLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(210.dp)
                ) {
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = size.minDimension / 2f - 10f

                        // Outer bezel ring
                        drawCircle(
                            color = outlineColor,
                            radius = outerRadius,
                            center = center,
                            style = Stroke(width = 4f)
                        )
                        drawCircle(
                            color = surfaceColor,
                            radius = outerRadius - 4f,
                            center = center
                        )

                        // Rotate compass dial opposite to device azimuth so North always points true magnetic North
                        rotate(degrees = -liveAzimuthDeg, pivot = center) {
                            // Highlight Sacred Ishan Kon (NE: 22.5°..67.5° -> canvas 0° is East so -90 offset)
                            drawArc(
                                color = primaryColor.copy(alpha = 0.22f),
                                startAngle = -90f + 22.5f,
                                sweepAngle = 45f,
                                useCenter = true
                            )

                            // Highlight Today's Disha Shool sector in red
                            val shoolStart = -90f + todayDishaShool.shoolDirection.centerAzimuthDeg - 22.5f
                            drawArc(
                                color = errorColor.copy(alpha = 0.22f),
                                startAngle = shoolStart,
                                sweepAngle = 45f,
                                useCenter = true
                            )

                            // 8 Vastu direction spokes & ticks
                            for (i in 0 until 8) {
                                val deg = i * 45f
                                val rad = ((deg - 90f) * PI / 180.0)
                                val inner = outerRadius * 0.72f
                                val sx = center.x + (inner * cos(rad)).toFloat()
                                val sy = center.y + (inner * sin(rad)).toFloat()
                                val ex = center.x + (outerRadius * cos(rad)).toFloat()
                                val ey = center.y + (outerRadius * sin(rad)).toFloat()
                                drawLine(
                                    color = if (i == 0) errorColor else if (i == 1) primaryColor else outlineColor,
                                    start = Offset(sx, sy),
                                    end = Offset(ex, ey),
                                    strokeWidth = if (i % 2 == 0) 5f else 3f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // North magnetic needle (red arrow pointing North, muted south tail)
                            val northTip = Offset(center.x, center.y - outerRadius * 0.65f)
                            val southTip = Offset(center.x, center.y + outerRadius * 0.45f)
                            val needlePath = Path().apply {
                                moveTo(northTip.x, northTip.y)
                                lineTo(center.x - 10f, center.y)
                                lineTo(center.x + 10f, center.y)
                                close()
                            }
                            drawPath(needlePath, color = errorColor)
                            drawLine(
                                color = secondaryColor,
                                start = center,
                                end = southTip,
                                strokeWidth = 6f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(color = primaryColor, radius = 9f, center = center)
                        }

                        // Fixed top Lubber pointer showing device facing direction
                        val pointerPath = Path().apply {
                            moveTo(center.x, 0f)
                            lineTo(center.x - 10f, 16f)
                            lineTo(center.x + 10f, 16f)
                            close()
                        }
                        drawPath(pointerPath, color = primaryColor)
                    }

                    // Cardinal labels overlaid cleanly
                    Text("N", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = errorColor, modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
                    Text("S", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
                    Text("E", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp))
                    Text("W", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterStart).padding(start = 18.dp))
                }

                if (!hasHardwareCompass) {
                    Text(
                        text = "Tip: Rotate a phone with a built-in magnetometer for live heading; all 8 Vastu zones & today's Disha Shool guidance remain active below.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Facing: ${activeDirection.englishName} · ${activeDirection.vedicName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Deity: ${activeDirection.rulingDeity} · Element: ${activeDirection.element}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ideal Vastu Use: ${activeDirection.idealUse}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = activeDirection.pujaTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick 8-Direction Reference Strip
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VastuDirection.entries.forEach { dir ->
                val isShool = dir == todayDishaShool.shoolDirection
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isShool) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    else if (dir == VastuDirection.NORTH_EAST) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                    modifier = Modifier.width(128.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${dir.shortCode} · ${dir.vedicName.substringBefore(" ")}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isShool) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isShool) "Avoid Travel Today" else dir.idealUse.substringBefore(","),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FestivalPrasadRecipeSection(
    checkedIngredientIds: Set<String>,
    onToggleIngredient: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(PrasadRecipeCategory.ALL) }
    var fastingOnly by remember { mutableStateOf(false) }
    var expandedRecipeId by remember { mutableStateOf<String?>(FestivalPrasadRecipeEngine.RECIPES.firstOrNull()?.id) }

    val recipes = remember(selectedCategory, fastingOnly) {
        FestivalPrasadRecipeEngine.filterRecipes(selectedCategory, fastingOnly)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrasadRecipeCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) },
                    leadingIcon = if (cat == PrasadRecipeCategory.ALL) {
                        { Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier.testTag("recipe_cat_${cat.name.lowercase()}")
                )
            }
            FilterChip(
                selected = fastingOnly,
                onClick = { fastingOnly = !fastingOnly },
                label = { Text("Satvik / Vrat Only") },
                modifier = Modifier.testTag("recipe_fasting_only_chip")
            )
        }

        recipes.forEach { recipe ->
            PrasadRecipeCard(
                recipe = recipe,
                isExpanded = expandedRecipeId == recipe.id,
                checkedIngredientIds = checkedIngredientIds,
                onToggleExpand = {
                    expandedRecipeId = if (expandedRecipeId == recipe.id) null else recipe.id
                },
                onToggleIngredient = onToggleIngredient
            )
        }
    }
}

@Composable
private fun PrasadRecipeCard(
    recipe: FestivalPrasadRecipe,
    isExpanded: Boolean,
    checkedIngredientIds: Set<String>,
    onToggleExpand: () -> Unit,
    onToggleIngredient: (String) -> Unit
) {
    val checkedCount = recipe.ingredients.count { it.id in checkedIngredientIds }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .testTag("recipe_card_${recipe.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${recipe.nativeTitle} · ${recipe.region} · ${recipe.prepTimeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse recipe" else "Expand recipe"
                )
            }
            Text(
                text = "Festivals: ${recipe.linkedFestivals}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = recipe.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isExpanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Ingredients Checklist ($checkedCount/${recipe.ingredients.size} ready)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                recipe.ingredients.forEach { ing ->
                    val checked = ing.id in checkedIngredientIds
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleIngredient(ing.id) }
                            .testTag("recipe_ing_${ing.id}")
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { onToggleIngredient(ing.id) })
                        Text(
                            text = ing.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Traditional Preparation Steps",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                recipe.steps.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun LongWeekendPlannerSection(
    displayedYear: Int,
    selectedState: IndianState,
    opportunities: List<LongWeekendOpportunity>,
    onJumpToDate: (CalendarDate) -> Unit,
    onSaveToCalendar: (LongWeekendOpportunity) -> Unit
) {
    var filterMode by remember { mutableStateOf(0) } // 0=All, 1=Natural (0 leave), 2=Smart 1-Day Bridge
    val filtered = remember(opportunities, filterMode) {
        when (filterMode) {
            1 -> opportunities.filter { it.leaveDaysNeeded == 0 }
            2 -> opportunities.filter { it.leaveDaysNeeded > 0 }
            else -> opportunities
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$displayedYear Long-Weekend & Leave Planner · ${selectedState.displayName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Found ${opportunities.size} breaks (${opportunities.count { it.leaveDaysNeeded == 0 }} natural · ${opportunities.count { it.leaveDaysNeeded > 0 }} smart 1-day bridge leaves)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterMode == 0,
                onClick = { filterMode = 0 },
                label = { Text("All (${opportunities.size})") },
                modifier = Modifier.testTag("long_weekend_filter_all")
            )
            FilterChip(
                selected = filterMode == 1,
                onClick = { filterMode = 1 },
                label = { Text("0-Leave Natural") },
                modifier = Modifier.testTag("long_weekend_filter_natural")
            )
            FilterChip(
                selected = filterMode == 2,
                onClick = { filterMode = 2 },
                label = { Text("1-Day Bridge Leave") },
                modifier = Modifier.testTag("long_weekend_filter_bridge")
            )
        }

        if (filtered.isEmpty()) {
            Text(
                text = "No matching long-weekend breaks found for this filter in $displayedYear. Try switching filter or year.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            filtered.forEach { opp ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().testTag("long_weekend_card_${opp.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opp.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = if (opp.leaveDaysNeeded == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${opp.totalDaysOff} DAYS OFF",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (opp.leaveDaysNeeded == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "${opp.startIso} → ${opp.endIso}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = opp.bridgeLeaveHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Festivals: ${opp.festivalsIncluded.joinToString(" · ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onJumpToDate(CalendarDate(displayedYear, opp.monthOneBased, opp.dayOfMonth))
                                },
                                modifier = Modifier.weight(1f).testTag("long_weekend_jump_${opp.id}")
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("View Date")
                            }
                            Button(
                                onClick = { onSaveToCalendar(opp) },
                                modifier = Modifier.weight(1.2f).testTag("long_weekend_save_${opp.id}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save Plan")
                            }
                        }
                    }
                }
            }
        }
    }
}

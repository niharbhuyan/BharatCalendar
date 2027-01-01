package com.example.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.panchang.CelestialSkyCompassEngine
import com.example.localization.IndianLanguage
import com.example.viewmodel.CalendarDate
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class SkyCompassTargetMode(val label: String) {
    LIVE_MOON("Live Moon Sky"),
    MOONRISE_AR("Moonrise / Chandrodaya"),
    SUN_ARGHYA("Solar Bearing")
}

@Composable
fun CelestialSkyCompassCard(
    selectedDate: CalendarDate,
    latitude: Double,
    longitude: Double,
    locationLabel: String,
    language: IndianLanguage,
    useNativeNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var nowMinuteTicker by remember {
        mutableIntStateOf(Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) })
    }
    LaunchedEffect(Unit) {
        while (true) {
            val c = Calendar.getInstance()
            nowMinuteTicker = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
            delay(30_000L)
        }
    }

    var hasHardwareCompass by remember { mutableStateOf(false) }
    var sensorAzimuthDeg by remember { mutableFloatStateOf(90f) }
    var manualAzimuthDeg by rememberSaveable { mutableFloatStateOf(90f) }
    var targetMode by rememberSaveable { mutableStateOf(SkyCompassTargetMode.LIVE_MOON) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        fun computeAzimuthFromMatrix(rotMatrix: FloatArray): Float {
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val remapped = FloatArray(9)
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remapped)
            val orientation = FloatArray(3)
            SensorManager.getOrientation(remapped, orientation)
            return ((Math.toDegrees(orientation[0].toDouble()).toFloat() % 360f) + 360f) % 360f
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        sensorAzimuthDeg = computeAzimuthFromMatrix(rotMatrix)
                        hasHardwareCompass = true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotationSensor == null && hasGravity && hasMag) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        sensorAzimuthDeg = computeAzimuthFromMatrix(r)
                        hasHardwareCompass = true
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensorManager != null && rotationSensor != null) {
            hasHardwareCompass = true
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (sensorManager != null && accelSensor != null && magSensor != null) {
            hasHardwareCompass = true
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            hasHardwareCompass = false
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val activeAzimuth = if (hasHardwareCompass) sensorAzimuthDeg else manualAzimuthDeg
    val sky = remember(selectedDate, nowMinuteTicker, latitude, longitude, language.code) {
        CelestialSkyCompassEngine.computeSkyAtIst(
            year = selectedDate.year,
            monthOneBased = selectedDate.month,
            day = selectedDate.day,
            hour24Ist = (nowMinuteTicker / 60).coerceIn(0, 23),
            minuteIst = (nowMinuteTicker % 60).coerceIn(0, 59),
            latitudeDeg = latitude,
            longitudeDeg = longitude,
            language = language
        )
    }

    val targetAzimuth = when (targetMode) {
        SkyCompassTargetMode.LIVE_MOON -> sky.moonAzimuthDeg
        SkyCompassTargetMode.MOONRISE_AR -> sky.moonriseAzimuthDeg
        SkyCompassTargetMode.SUN_ARGHYA -> sky.sunAzimuthDeg
    }
    val alignment = remember(activeAzimuth, targetAzimuth, targetMode) {
        CelestialSkyCompassEngine.evaluateAlignment(
            deviceAzimuthDeg = activeAzimuth,
            targetName = targetMode.label,
            targetAzimuthDeg = targetAzimuth
        )
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("celestial_sky_compass_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = "Celestial Moon and Sky AR Compass",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Celestial & Moon Sky AR Compass",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (hasHardwareCompass) {
                            "Live sky sensor active · $locationLabel · ${sky.observationTimeIst}"
                        } else {
                            "Simulated Sky Dial (no hardware magnetometer) · $locationLabel"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasHardwareCompass) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Target Finder Mode Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkyCompassTargetMode.entries.forEach { mode ->
                    FilterChip(
                        selected = targetMode == mode,
                        onClick = { targetMode = mode },
                        label = { Text(mode.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sky_compass_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // Sky Dome Horizon Dial
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(200.dp)
                        .testTag("celestial_sky_compass_canvas")
                ) {
                    val radius = size.minDimension / 2f - 12f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer horizon ring & altitude ring
                    drawCircle(
                        color = outlineColor,
                        radius = radius,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = outlineColor.copy(alpha = 0.5f),
                        radius = radius * 0.5f,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )

                    // Rotate sky ring relative to phone heading (-activeAzimuth)
                    rotate(degrees = -activeAzimuth, pivot = center) {
                        val moonRadiusFraction = ((90f - sky.moonAltitudeDeg.coerceIn(0f, 90f)) / 90f)
                            .coerceIn(0.18f, 0.92f)
                        val moonRad = Math.toRadians((sky.moonAzimuthDeg - 90f).toDouble())
                        val moonPos = Offset(
                            x = center.x + (radius * moonRadiusFraction * cos(moonRad)).toFloat(),
                            y = center.y + (radius * moonRadiusFraction * sin(moonRad)).toFloat()
                        )
                        drawCircle(
                            color = tertiaryColor,
                            radius = 12f,
                            center = moonPos
                        )

                        val sunRadiusFraction = ((90f - sky.sunAltitudeDeg.coerceIn(0f, 90f)) / 90f)
                            .coerceIn(0.18f, 0.92f)
                        val sunRad = Math.toRadians((sky.sunAzimuthDeg - 90f).toDouble())
                        val sunPos = Offset(
                            x = center.x + (radius * sunRadiusFraction * cos(sunRad)).toFloat(),
                            y = center.y + (radius * sunRadiusFraction * sin(sunRad)).toFloat()
                        )
                        drawCircle(
                            color = primaryColor,
                            radius = 11f,
                            center = sunPos
                        )

                        // Target marker on rim
                        val tgtRad = Math.toRadians((targetAzimuth - 90f).toDouble())
                        val tgtRim = Offset(
                            x = center.x + (radius * cos(tgtRad)).toFloat(),
                            y = center.y + (radius * sin(tgtRad)).toFloat()
                        )
                        drawLine(
                            color = secondaryColor,
                            start = center,
                            end = tgtRim,
                            strokeWidth = 3f
                        )
                    }

                    // Fixed top camera reticle line (straight ahead)
                    drawLine(
                        color = if (alignment.isAligned) tertiaryColor else secondaryColor,
                        start = center,
                        end = Offset(center.x, center.y - radius),
                        strokeWidth = 5f
                    )
                }
            }

            // Alignment Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (alignment.isAligned) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = alignment.turnCue,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = sky.moonSightingAdvice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Celestial Telemetry Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkyMetricPill("Moon: ${sky.moonPhaseLabel} (${language.formatNumber(sky.moonIlluminationPercent, useNativeNumerals)}%)")
                SkyMetricPill("Moon Bearing: ${sky.compassBearingLabel} · Alt ${sky.moonAltitudeDeg.roundToInt()}°")
                SkyMetricPill("Moon Nakshatra: ${sky.moonNakshatraLabel} (${sky.moonRashiLabel})")
                SkyMetricPill("Sun: ${sky.sunNakshatraLabel} (${sky.sunRashiLabel}) · ${sky.sunAltitudeDeg.roundToInt()}°")
            }

            if (!hasHardwareCompass) {
                Column {
                    Text(
                        text = "Manual Azimuth Sweep: ${activeAzimuth.roundToInt()}° (${CelestialSkyCompassEngine.cardinalLabel(activeAzimuth)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = manualAzimuthDeg,
                        onValueChange = { manualAzimuthDeg = it },
                        valueRange = 0f..359f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("celestial_manual_azimuth_slider")
                    )
                }
            }
        }
    }
}

@Composable
private fun SkyMetricPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

package com.example.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.panchang.DailyDishaShoolInfo
import com.example.data.panchang.VastuDirection
import com.example.data.panchang.VastuDishaShoolEngine
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class SolarAzimuthSnapshot(
    val sunriseAzimuthDeg: Float,
    val sunsetAzimuthDeg: Float,
    val solarDeclinationDeg: Float,
    val arghyaEastAzimuthDeg: Float
)

/**
 * Pure-Kotlin Solar Azimuth calculator computing true sunrise/sunset horizon bearings for any
 * Indian latitude and day of year.
 */
object SolarAzimuthCalculator {

    fun computeForDateAndLatitude(
        year: Int,
        monthOneBased: Int,
        day: Int,
        latitudeDeg: Double
    ): SolarAzimuthSnapshot {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val latRad = Math.toRadians(latitudeDeg.coerceIn(-66.0, 66.0))
        // Cooper's solar declination formula
        val declDeg = 23.44 * sin(2.0 * PI * (284 + dayOfYear) / 365.0)
        val declRad = Math.toRadians(declDeg)
        val cosAz = (sin(declRad) / cos(latRad)).coerceIn(-1.0, 1.0)
        val sunriseAz = Math.toDegrees(acos(cosAz)).toFloat().coerceIn(55f, 125f)
        val sunsetAz = (360f - sunriseAz) % 360f
        return SolarAzimuthSnapshot(
            sunriseAzimuthDeg = sunriseAz,
            sunsetAzimuthDeg = sunsetAz,
            solarDeclinationDeg = declDeg.toFloat(),
            arghyaEastAzimuthDeg = sunriseAz
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SolarVastuCompassCard(
    year: Int,
    monthOneBased: Int,
    day: Int,
    latitude: Double,
    locationLabel: String,
    sunriseTime: String,
    sunsetTime: String,
    todayDishaShool: DailyDishaShoolInfo,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasHardwareCompass by remember { mutableStateOf(false) }
    var sensorAzimuthDeg by remember { mutableFloatStateOf(90f) }
    var manualCalibrationAzimuthDeg by remember { mutableFloatStateOf(90f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotMatrix = FloatArray(9)
                        val orientation = FloatArray(3)
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat() % 360f) + 360f) % 360f
                        sensorAzimuthDeg = deg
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
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat() % 360f) + 360f) % 360f
                        sensorAzimuthDeg = deg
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

    val activeAzimuth = if (hasHardwareCompass) sensorAzimuthDeg else manualCalibrationAzimuthDeg
    val activeZone = remember(activeAzimuth) { VastuDishaShoolEngine.directionForAzimuth(activeAzimuth) }
    val solar = remember(year, monthOneBased, day, latitude) {
        SolarAzimuthCalculator.computeForDateAndLatitude(year, monthOneBased, day, latitude)
    }
    val sunriseDelta = abs(((activeAzimuth - solar.sunriseAzimuthDeg + 540f) % 360f) - 180f)
    val isAlignedForSuryaArghya = sunriseDelta <= 15f
    val isIshanMandirAligned = activeZone == VastuDirection.NORTH_EAST

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("solar_vastu_compass_card")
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
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = "Live Solar and Vastu Compass",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Solar & Vastu Compass",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (hasHardwareCompass) {
                            "Live hardware magnetometer active · $locationLabel"
                        } else {
                            "No hardware compass sensor detected — Manual Solar Azimuth Calibration"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasHardwareCompass) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }

            // Rotating Vastu Mandala Dial
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(204.dp)
                        .testTag("solar_vastu_compass_dial")
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 10.dp.toPx()

                    // Outer Vastu Chakra circle
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.08f),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )

                    // Rotate dial opposite to device azimuth so North stays aligned
                    rotate(-activeAzimuth, pivot = center) {
                        // 8 Vastu spoke lines
                        VastuDirection.entries.forEach { dir ->
                            val rad = Math.toRadians((dir.centerAzimuthDeg - 90f).toDouble())
                            val endPt = Offset(
                                center.x + (radius * cos(rad)).toFloat(),
                                center.y + (radius * sin(rad)).toFloat()
                            )
                            drawLine(
                                color = outlineColor.copy(alpha = 0.5f),
                                start = center,
                                end = endPt,
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Disha Shool caution ray
                        val shoolRad = Math.toRadians((todayDishaShool.shoolDirection.centerAzimuthDeg - 90f).toDouble())
                        drawCircle(
                            color = errorColor,
                            radius = 6.dp.toPx(),
                            center = Offset(
                                center.x + ((radius - 14.dp.toPx()) * cos(shoolRad)).toFloat(),
                                center.y + ((radius - 14.dp.toPx()) * sin(shoolRad)).toFloat()
                            )
                        )

                        // Sunrise Solar Beacon
                        val sunRad = Math.toRadians((solar.sunriseAzimuthDeg - 90f).toDouble())
                        drawCircle(
                            color = Color(0xFFF59E0B),
                            radius = 9.dp.toPx(),
                            center = Offset(
                                center.x + ((radius - 14.dp.toPx()) * cos(sunRad)).toFloat(),
                                center.y + ((radius - 14.dp.toPx()) * sin(sunRad)).toFloat()
                            )
                        )

                        // Sunset Beacon
                        val setRad = Math.toRadians((solar.sunsetAzimuthDeg - 90f).toDouble())
                        drawCircle(
                            color = secondaryColor,
                            radius = 7.dp.toPx(),
                            center = Offset(
                                center.x + ((radius - 14.dp.toPx()) * cos(setRad)).toFloat(),
                                center.y + ((radius - 14.dp.toPx()) * sin(setRad)).toFloat()
                            )
                        )

                        // North Needle pointer
                        val northPath = Path().apply {
                            moveTo(center.x, center.y - radius + 18.dp.toPx())
                            lineTo(center.x - 10.dp.toPx(), center.y)
                            lineTo(center.x + 10.dp.toPx(), center.y)
                            close()
                        }
                        drawPath(northPath, color = tertiaryColor)
                    }

                    // Fixed top facing line (where phone/devotee is facing)
                    drawLine(
                        color = primaryColor,
                        start = center,
                        end = Offset(center.x, center.y - radius + 4.dp.toPx()),
                        strokeWidth = 3.dp.toPx()
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 7.dp.toPx(),
                        center = center
                    )
                }
            }

            if (!hasHardwareCompass) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CompassCalibration, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Manual Bearing: ${manualCalibrationAzimuthDeg.roundToInt()}° (${activeZone.shortCode})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Slider(
                        value = manualCalibrationAzimuthDeg,
                        onValueChange = { manualCalibrationAzimuthDeg = it },
                        valueRange = 0f..359f,
                        modifier = Modifier.testTag("manual_compass_azimuth_slider")
                    )
                }
            }

            // Live Alignment Status Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isAlignedForSuryaArghya) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text(
                            text = if (isAlignedForSuryaArghya) {
                                "Surya Arghya East Locked (${solar.sunriseAzimuthDeg.roundToInt()}°)"
                            } else {
                                "Sunrise Azimuth: ${solar.sunriseAzimuthDeg.roundToInt()}° · Sunset: ${solar.sunsetAzimuthDeg.roundToInt()}°"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (isIshanMandirAligned) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Ishan Kon (Mandir Zone)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Active Vastu Zone Details + Disha Shool Travel Caution
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${activeAzimuth.roundToInt()}° · ${activeZone.englishName} (${activeZone.vedicName})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Deity: ${activeZone.rulingDeity} · Element: ${activeZone.element}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = activeZone.pujaTip,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "🌅 $sunriseTime · 🌇 $sunsetTime · ${todayDishaShool.shoolTitle}: Avoid ${todayDishaShool.shoolDirection.englishName} travel without ${todayDishaShool.traditionalRemedy}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

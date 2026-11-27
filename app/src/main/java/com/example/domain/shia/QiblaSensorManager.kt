package com.example.domain.shia

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CompassState(
    val azimuthDegrees: Float = 0f,
    val hasHardwareSensor: Boolean = true
)

object QiblaMath {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    /**
     * Returns clockwise bearing in degrees [0, 360) from True North toward the Kaaba in Makkah.
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Float {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - longitude)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val theta = atan2(y, x)
        val degrees = (Math.toDegrees(theta) + 360.0) % 360.0
        return degrees.toFloat()
    }
}

@Composable
fun rememberCompassState(enabled: Boolean): State<CompassState> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(CompassState()) }
    val smoothedAzimuth = remember { mutableFloatStateOf(0f) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magnetSensor == null))) {
            state.value = CompassState(azimuthDegrees = 0f, hasHardwareSensor = false)
            return@DisposableEffect onDispose {}
        }

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeomagnetic = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                var rawAzimuthDeg: Float? = null
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        rawAzimuthDeg = ((orientationAngles[0] * 180f / PI.toFloat()) + 360f) % 360f
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasGeomagnetic = true
                    }
                }

                if (rawAzimuthDeg == null && hasGravity && hasGeomagnetic) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        rawAzimuthDeg = ((orientationAngles[0] * 180f / PI.toFloat()) + 360f) % 360f
                    }
                }

                rawAzimuthDeg?.let { target ->
                    val current = smoothedAzimuth.floatValue
                    var delta = target - current
                    if (delta > 180f) delta -= 360f
                    if (delta < -180f) delta += 360f
                    val next = (current + 0.18f * delta + 360f) % 360f
                    smoothedAzimuth.floatValue = next
                    state.value = CompassState(azimuthDegrees = next, hasHardwareSensor = true)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return state
}

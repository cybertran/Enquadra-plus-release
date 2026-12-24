package com.cybertran.enquadraplus.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal fun compassCardinalDirection(degrees: Float): String {
    require(degrees.isFinite()) { "Ângulo da bússola inválido." }
    val normalized = ((degrees % 360f) + 360f) % 360f
    val labels = listOf("N", "NE", "L", "SE", "S", "SO", "O", "NO")
    return labels[((normalized + 22.5f) / 45f).toInt() % 8]
}

/**
 * Magnetic heading from Android's rotation-vector sensor; no GPS, camera,
 * microphone, internet or location permission. Never a calibrated instrument.
 */
@Composable
internal fun CompassToolScreen(contentPadding: PaddingValues) {
    val context = LocalContext.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val rotationVector = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    var heading by remember { mutableStateOf<Float?>(null) }
    var listening by remember { mutableStateOf(false) }

    DisposableEffect(sensorManager, rotationVector) {
        if (rotationVector == null) {
            listening = false
            heading = null
            onDispose {}
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) return
                    val matrix = FloatArray(9)
                    SensorManager.getRotationMatrixFromVector(matrix, event.values)
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(matrix, orientation)
                    val newHeading = Math.toDegrees(orientation[0].toDouble())
                        .toFloat().let { ((it % 360f) + 360f) % 360f }
                    if (newHeading.isFinite()) heading = newHeading
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            listening = sensorManager.registerListener(
                listener, rotationVector, SensorManager.SENSOR_DELAY_UI,
            )
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Bússola de referência",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = when {
                            rotationVector == null -> "Sensor de orientação indisponível."
                            !listening -> "Não foi possível iniciar o sensor."
                            heading == null -> "Aguardando leitura do sensor…"
                            else -> "${heading!!.toInt()}°  ${compassCardinalDirection(heading!!)}"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "N = norte magnético; L = leste; S = sul; O = oeste. " +
                            "Mantenha o aparelho nivelado e afaste objetos metálicos.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        item {
            Text(
                text = "Leitura aproximada do sensor do aparelho. Pode sofrer interferências " +
                    "e não considera declinação magnética, calibração profissional ou " +
                    "referencial geográfico verdadeiro. Não use para navegação crítica " +
                    "ou como medição pericial.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

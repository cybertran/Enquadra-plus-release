package com.cybertran.enquadraplus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
internal fun GlassTransmittanceQuickCheck() {
    var measured by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf("essential") }
    var mirrors by rememberSaveable { mutableStateOf("unknown") }
    val percent = measured.trim().replace(',', '.').toDoubleOrNull()
    val result = interpretMeasuredTransmittance(
        percent,
        if (area == "essential") VehicleGlassArea.ESSENTIAL else VehicleGlassArea.OTHER,
        when (mirrors) {
            "yes" -> true
            "no" -> false
            else -> null
        },
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Conferência de transmitância medida",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            HorizontalChoicePills(
                options = listOf(
                    "essential" to "Para-brisa / lateral dianteiro",
                    "other" to "Outra área envidraçada",
                ),
                selectedId = area,
                onSelect = { area = it },
            )
            if (area == "other") {
                Text(
                    text = "Retrovisores externos nos dois lados?",
                    style = MaterialTheme.typography.bodySmall,
                )
                HorizontalChoicePills(
                    options = listOf(
                        "unknown" to "Não conferido",
                        "yes" to "Sim",
                        "no" to "Não",
                    ),
                    selectedId = mirrors,
                    onSelect = { mirrors = it },
                )
            }
            OutlinedTextField(
                value = measured,
                onValueChange = { if (it.length <= 6) measured = it },
                label = { Text("Transmitância medida (%)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            if (measured.isNotBlank()) {
                Text(
                    text = if (percent == null) {
                        "Digite um percentual válido (ex.: 69,5)."
                    } else {
                        result
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = "A medição deve ser efetuada com instrumento adequado. " +
                    "Não avalia bolhas, refletividade, identificação ou exceções.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun ChildRestraintQuickCheck() {
    var age by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("") }

    fun parse(raw: String): Double? = raw.trim().replace(',', '.').toDoubleOrNull()
    val anyEntered = listOf(age, weight, height).any { it.isNotBlank() }
    val valid = listOf(age, weight, height).all {
        it.isBlank() || parse(it) != null
    }
    val options = if (valid) {
        possibleChildRestraints(
            age.takeIf { it.isNotBlank() }?.let(::parse),
            weight.takeIf { it.isNotBlank() }?.let(::parse),
            height.takeIf { it.isNotBlank() }?.let(::parse),
        )
    } else emptyList()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Conferência inicial do dispositivo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            OutlinedTextField(
                value = age,
                onValueChange = { if (it.length <= 6) age = it },
                label = { Text("Idade em anos (ex.: 4,5)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { if (it.length <= 6) weight = it },
                label = { Text("Peso em kg") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            OutlinedTextField(
                value = height,
                onValueChange = { if (it.length <= 6) height = it },
                label = { Text("Altura em cm") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            if (anyEntered) {
                Text(
                    text = when {
                        !valid -> "Corrija os números informados."
                        options.isEmpty() -> "Não foi possível sugerir dispositivo com os valores fornecidos; confira o Anexo da Res. 819/2021."
                        else -> "Possibilidades previstas no Anexo: " + options.joinToString(" • ")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = "Faixas de idade, peso e altura podem se sobrepor. Confirme " +
                    "todos os limites do fabricante, características do banco, " +
                    "airbag e exceções da Resolução 819/2021. Não conclui infração.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

package com.cybertran.enquadraplus.ui

/**
 * These helpers are descriptive, never legal classifiers of an infraction.
 * Their outputs MUST be shown alongside applicable exceptions and source URLs.
 */
internal enum class VehicleGlassArea { ESSENTIAL, OTHER }

internal fun interpretMeasuredTransmittance(
    percent: Double?,
    area: VehicleGlassArea,
    mirrorsOnBothSides: Boolean?,
): String {
    if (percent == null) return "Informe uma medição válida de transmitância do conjunto vidro-película."
    if (!percent.isFinite() || percent < 0.0 || percent > 100.0) {
        return "Percentual inválido: informe um valor entre 0 e 100."
    }
    if (area == VehicleGlassArea.ESSENTIAL) {
        return if (percent < 70.0) {
            "A medição informada ficou abaixo de 70%, referência do art. 4º, I, da " +
                "Resolução 960/2022. Confirme método de medição, área e exceções antes " +
                "de avaliar a ficha MBFT."
        } else {
            "A medição informada atingiu 70% ou mais. Isso verifica apenas o parâmetro " +
                "de transmitância do art. 4º, I; não atesta regularidade da película."
        }
    }
    return when (mirrorsOnBothSides) {
        true -> "A Resolução 989/2022 admite transmitância inferior a 70% nas áreas " +
            "não indispensáveis quando há retrovisores externos em ambos os lados. " +
            "Não há conclusão automática pela medição informada."
        false, null -> "A flexibilização do art. 4º, II, depende da presença de " +
            "retrovisores externos em ambos os lados. Confirme essa condição e " +
            "o texto vigente; o valor informado não decide a infração."
    }
}

/** Candidate devices from Res. 819/2021 Annex, never a unique legal determination. */
internal fun possibleChildRestraints(
    ageYears: Double?,
    weightKg: Double?,
    heightCm: Double?,
): List<String> {
    fun valid(value: Double?, max: Double): Boolean =
        value != null && value.isFinite() && value >= 0.0 && value <= max
    if (ageYears != null && !valid(ageYears, 18.0)) return emptyList()
    if (weightKg != null && !valid(weightKg, 150.0)) return emptyList()
    if (heightCm != null && !valid(heightCm, 230.0)) return emptyList()
    if (ageYears == null && weightKg == null && heightCm == null) return emptyList()

    return buildList {
        if ((ageYears != null && ageYears <= 1.0) ||
            (weightKg != null && weightKg <= 13.0)
        ) add("Bebê conforto ou dispositivo conversível")
        if ((ageYears != null && ageYears > 1.0 && ageYears <= 4.0) ||
            (weightKg != null && weightKg >= 9.0 && weightKg <= 18.0)
        ) add("Cadeirinha")
        if ((ageYears != null && ageYears > 4.0 && ageYears <= 7.5) ||
            (weightKg != null && weightKg >= 15.0 && weightKg <= 36.0 &&
                heightCm != null && heightCm <= 145.0)
        ) add("Assento de elevação")
        if ((ageYears != null && ageYears > 7.5 && ageYears <= 10.0) ||
            (heightCm != null && heightCm > 145.0)
        ) add("Cinto de segurança do veículo")
    }.distinct()
}

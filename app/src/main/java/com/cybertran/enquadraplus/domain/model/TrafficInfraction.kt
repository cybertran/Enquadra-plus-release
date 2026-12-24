package com.cybertran.enquadraplus.domain.model

data class TrafficInfraction(
    val id: String,
    val code: String,
    val article: String,
    val shortDescription: String,
    val description: String,
    val contentStatus: InfractionContentStatus,
    val classification: InfractionClassification,
    val points: Int?,
    val offenderResponsibility: String?,
    val authority: String?,
    val verificationMethod: String?,
    val penalty: String?,
    val administrativeMeasure: String?,
    val canConfigureTrafficCrime: Boolean,
    val legalBasis: List<String>,
    val whenToCite: List<String>,
    val whenNotToCite: List<String>,
    val definitionsAndProcedures: List<String>,
    val aitOfficialObservations: List<String>,
    val sourceConflicts: List<String> = emptyList(),
    val relatedCodes: List<String>,
    val relatedInfractions: List<RelatedInfractionReference>,
    val sources: List<OfficialSourceReference>,
) {
    // The imported points remain the exact transcription of the official MBFT.
    // This reviewed exception applies only to the documented 611-40 conflict.
    val hasReviewedPointsConflict: Boolean
        get() = contentStatus == InfractionContentStatus.SOURCE_CONFLICT &&
            code == "611-40" && article == "Art. 213, II" &&
            classification == InfractionClassification.SERIOUS && points == 7

    val operationalPoints: Int?
        get() = if (hasReviewedPointsConflict) 5 else points

    val hasReviewedAlcoholMeasureConflict: Boolean
        get() {
            val expectedArticle = when (code) {
                "516-91", "516-92" -> "Art. 165"
                "757-91", "757-92" -> "Art. 165-A"
                else -> return false
            }
            return contentStatus == InfractionContentStatus.SOURCE_CONFLICT &&
                article == expectedArticle &&
                classification == InfractionClassification.VERY_SERIOUS &&
                points == null &&
                administrativeMeasure.orEmpty().contains(
                    "recolhimento do documento de habilitação e retenção do veículo",
                    ignoreCase = true,
                ) &&
                sourceConflicts.any { conflict ->
                    conflict.contains("art. 12", ignoreCase = true) &&
                        conflict.contains("recolhimento", ignoreCase = true) &&
                        conflict.contains("1.031/2026")
                }
        }
}

enum class InfractionContentStatus {
    VERIFIED,
    PARTIAL_VALIDATION,
    MANUAL_REVIEW_REQUIRED,
    SOURCE_CONFLICT,
}

enum class InfractionClassification {
    LIGHT,
    MEDIUM,
    SERIOUS,
    VERY_SERIOUS,
    OTHER,
}

data class OfficialSourceReference(
    val agency: String,
    val document: String,
    val section: String?,
    val officialUrl: String?,
    val effectiveFrom: String?,
    val lastCheckedAt: String,
)

enum class InfractionRelationType {
    ALTERNATIVE,
    CONCOMITANT,
    PREREQUISITE,
    RELATED,
}

data class RelatedInfractionReference(
    val code: String,
    val type: InfractionRelationType,
    val reason: String?,
    val evidence: List<String>,
    val sourceField: String?,
    val origin: String,
)

package com.cybertran.enquadraplus.data.update

/** Discovery only: known acts must be visible before claiming no update.
 * Unknown amendments still block; no patch is authorized by this helper.
 */
internal object MbftIndexDiscovery {
    private val reference = Regex("""\b985(?:/22)?\b""", RegexOption.IGNORE_CASE)

    data class Result(
        val missingKnown: List<Pair<Int, Int>>,
        val detected: List<NormativeUpdateRecord>,
    )

    fun inspect(
        records: List<NormativeUpdateRecord>,
        recognized: Set<Pair<Int, Int>>,
    ): Result {
        val resolutions = records.filter { it.agency == "CONTRAN" && it.actType == "RESOLUÇÃO" }
        val present = resolutions.map { it.number to it.year }.toSet()
        val missing = ((recognized + (985 to 2022)) - present)
            .sortedWith(compareBy<Pair<Int, Int>> { it.second }.thenBy { it.first })
        val detected = resolutions.filter { act ->
            (act.number to act.year) in recognized ||
                (act.number != 985 && act.year >= 2023 &&
                    reference.containsMatchIn(act.subject + " " + act.status.orEmpty()))
        }
        return Result(missing, detected)
    }
}

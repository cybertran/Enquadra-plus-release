package com.cybertran.enquadraplus.data.update

import com.cybertran.enquadraplus.data.local.NormativeActEntity

/**
 * Children derived from an older legal record remain valid only while the
 * identity, subject, enactment date and official document reference remain
 * unchanged. Status, publication-date and display-label updates do not
 * rewrite the original official document or invalidate its audited text.
 * Fetch timestamps never invalidate independently audited full text.
 */
internal object NormativeDependentRetention {
    fun invalidatedActIds(
        installed: List<NormativeActEntity>,
        incoming: List<NormativeUpdateRecord>,
    ): List<String> {
        val incomingById = incoming.associateBy(NormativeUpdateRecord::id)
        return installed.mapNotNull { old ->
            val fresh = incomingById[old.id]
            if (
                fresh == null ||
                old.agency != fresh.agency ||
                old.actType != fresh.actType ||
                old.number != fresh.number ||
                old.year != fresh.year ||
                old.actDate != fresh.actDate ||
                old.subject != fresh.subject ||
                old.officialUrl != fresh.officialUrl ||
                old.sourcePageUrl != fresh.sourcePageUrl
            ) {
                old.id
            } else {
                null
            }
        }
    }
}

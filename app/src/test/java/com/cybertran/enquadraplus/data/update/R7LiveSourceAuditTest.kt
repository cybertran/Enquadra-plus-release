package com.cybertran.enquadraplus.data.update

import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Opt-in runner-only observation with the actual Android codecs and R6 assets.
 * No Room writes, application promotion, signing or publication.
 */
class R7LiveSourceAuditTest {
    private fun output(): File {
        assumeTrue("Live audit disabled for ordinary offline suites", System.getenv("ENQUADRA_R7_LIVE") == "1")
        return File(requireNotNull(System.getenv("ENQUADRA_R7_EVIDENCE_DIR"))).apply {
            check(isDirectory || mkdirs())
        }
    }

    private fun asset(path: String) = listOf(
        File("src/main/assets", path), File("app/src/main/assets", path),
    ).first(File::isFile).readText(Charsets.UTF_8)

    private fun writeReport(dir: File, name: String, report: Map<String, Any?>) {
        File(dir, "$name.json").writeText(CanonicalJson.encode(report) + "\n", Charsets.UTF_8)
    }

    private fun capture(dir: File, name: String, fetch: OfficialFetchResult) {
        check(CanonicalJson.sha256Upper(fetch.bytes) == fetch.sha256)
        File(dir, "$name.html").writeBytes(fetch.bytes)
        writeReport(dir, "$name-source", mapOf(
            "requestedUrl" to fetch.requestedUrl, "finalUrl" to fetch.finalUrl,
            "contentType" to fetch.contentType, "sha256" to fetch.sha256,
            "size" to fetch.bytes.size,
        ))
    }

    @Test
    fun ctbLiveTransportAndParser() = runBlocking {
        val dir = output()
        val day = LocalDate.now(ZoneOffset.UTC).toString()
        val baseline = CtbUpdateCodec.parse(asset("ctb/articles.json"))
        CtbUpdateCodec.validate(baseline).requireValid("R6 CTB baseline")
        try {
            val fetch = OfficialSourceClient().fetch(OfficialSourcePolicy.ctbSource())
            capture(dir, "ctb", fetch)
            val candidate = CtbUpdateCodec.build(fetch, day)
            val diff = CtbUpdateCodec.diff(baseline, candidate)
            val validation = CtbUpdateCodec.validateDiff(diff)
            writeReport(dir, "ctb-review", mapOf(
                "baseline" to baseline.version, "candidate" to candidate.version,
                "diff" to diff.shortSummary(),
                "issues" to validation.issues.map { it.code },
            ))
            validation.requireValid("Live CTB transition")
        } catch (error: SourceUnavailableException) {
            writeReport(dir, "ctb-failure", mapOf("failure" to error.message, "baseline" to baseline.version))
            throw error
        }
    }

    @Test
    fun normativeLivePerActAudit() = runBlocking {
        val dir = output()
        val day = LocalDate.now(ZoneOffset.UTC)
        val baseline = NormativeUpdateCodec.parse(asset("norms/acts.json"))
        NormativeUpdateCodec.validate(baseline).requireValid("R6 normative baseline")
        val client = OfficialSourceClient()
        val pages = OfficialSourcePolicy.normativeSources(day.year).mapIndexed { index, spec ->
            val fetch = client.fetch(spec)
            capture(dir, "norm-$index", fetch)
            spec to fetch
        }
        val raw = NormativeUpdateCodec.build(pages, day.toString())
        val reconciled = NormativeUpdateCodec.preserveKnownGoodLinks(baseline, raw)
        val candidate = reconciled.candidate
        val diff = NormativeUpdateCodec.diff(baseline, candidate)
        val validation = NormativeUpdateCodec.validateTransition(baseline, candidate, diff)
        val old = baseline.records.associateBy { it.id }
        val new = candidate.records.associateBy { it.id }
        val changes = old.keys.intersect(new.keys).sorted().mapNotNull { id ->
            val before = old.getValue(id).toMap() - "lastCheckedAt"
            val after = new.getValue(id).toMap() - "lastCheckedAt"
            val fields = before.keys.filter { before[it] != after[it] }
            if (fields.isEmpty()) null else mapOf(
                "id" to id,
                "fields" to fields.associateWith { mapOf("before" to before[it], "after" to after[it]) },
            )
        }
        check(changes.size == diff.changed)
        val mbftRegistry = MbftUpdateCodec.parseRegistry(asset(MbftUpdateCodec.REGISTRY_ASSET_PATH))
        val mbft = MbftIndexDiscovery.inspect(raw.records, mbftRegistry.recognizedAmendments)
        val unknownMbft = mbft.detected.filter { (it.number to it.year) !in mbftRegistry.recognizedAmendments }
        val parity = NormativeUpdateCodec.hasStableCoreParity(baseline, raw)
        writeReport(dir, "normative-review", mapOf(
            "baseline" to baseline.version, "candidate" to candidate.version,
            "diff" to diff.shortSummary(),
            "added" to (new.keys - old.keys).sorted().map { new.getValue(it).toMap() },
            "missing" to (old.keys - new.keys).sorted().map { old.getValue(it).toMap() },
            "changed" to changes,
            "changedFieldCounts" to NormativeUpdateCodec.changedFieldCounts(baseline, candidate),
            "retainedLinks" to reconciled.retainedOfficialLinks,
            "stableCoreParity" to parity,
            "issues" to validation.issues.map { it.code },
            "mbftMissingKnown" to mbft.missingKnown.map { "${it.first}/${it.second}" },
            "mbftUnknown" to unknownMbft.map { it.id },
        ))
        validation.requireValid("Live normative transition")
        check(parity) { "Normative parser calibration requires review" }
        check(mbft.missingKnown.isEmpty() && unknownMbft.isEmpty()) { "MBFT discovery requires review" }
    }
}

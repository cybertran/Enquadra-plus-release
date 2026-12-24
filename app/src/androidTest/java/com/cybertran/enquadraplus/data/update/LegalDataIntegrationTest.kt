package com.cybertran.enquadraplus.data.update

import android.content.ContextWrapper
import android.util.Log
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import com.cybertran.enquadraplus.EnquadraApplication
import com.cybertran.enquadraplus.data.importer.CtbAssetImporter
import com.cybertran.enquadraplus.data.importer.MbftAssetImporter
import com.cybertran.enquadraplus.data.importer.NormativeAssetImporter
import com.cybertran.enquadraplus.data.importer.NormativeFullTextAssetImporter
import com.cybertran.enquadraplus.data.importer.RelationsAssetImporter
import com.cybertran.enquadraplus.data.local.EnquadraDatabase
import com.cybertran.enquadraplus.data.repository.OfflineNormativeRepository
import com.cybertran.enquadraplus.ui.auditedDouPublication
import com.cybertran.enquadraplus.ui.loadOfficialPdfPage
import com.cybertran.enquadraplus.ui.matchesAuditedDouHash
import java.security.MessageDigest
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Real Room/SQLite, bundled assets and disposable test-only generations. */
class LegalDataIntegrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun phase(name: String) { Log.i("EnquadraIntegration", name) }

    @Before
    fun awaitActualApplicationStartup() = runBlocking {
        phase("startup:await")
        val app = context.applicationContext as EnquadraApplication
        app.awaitStartup()
        // Verify the real application's own database before the disposable fixture.
        val act = requireNotNull(app.container.normativeRepository.findById("contran-resolucao-2026-1031"))
        assertFalse("Real startup failed to import normative text", act.fullText.isNullOrBlank())
        assertTrue(app.container.normativeRepository.search("etilômetro").first().any { it.id == act.id })
        phase("startup:verified")
    }

    private fun asset(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    private fun open(name: String): EnquadraDatabase =
        Room.databaseBuilder(context, EnquadraDatabase::class.java, name).build()

    private suspend fun install(db: EnquadraDatabase) {
        phase("fixture:mbft")
        MbftAssetImporter(context, db).importIfNeeded()
        phase("fixture:relations")
        RelationsAssetImporter(context, db).importIfNeeded()
        phase("fixture:ctb")
        CtbAssetImporter(context, db).importIfNeeded()
        phase("fixture:catalog")
        NormativeAssetImporter(context, db).importIfNeeded()
        phase("fixture:fulltext")
        NormativeFullTextAssetImporter(context, db).importIfAvailable()
        phase("fixture:import-complete")
    }

    @Test
    fun offlineSearchPromotionPersistenceAndRollback() {
        runBlocking {
            val token = UUID.randomUUID().toString()
            val name = "enquadra-integration-" + token + ".db"
            val root = File(context.cacheDir, "integration-generations-" + token).apply { mkdirs() }
            val isolated = object : ContextWrapper(context) {
                override fun getFilesDir(): File = root
            }
            var db = open(name)
            try {
                install(db)
                val catalog = NormativeUpdateCodec.parse(asset("norms/acts.json"))
                val ctb = CtbUpdateCodec.parse(asset("ctb/articles.json"))
                val expectedTexts = JSONObject(asset("norms/fulltext/manifest.json")).getInt("recordCount")
                val expectedLinks = JSONObject(asset("infraction_norm_links.json")).getInt("recordCount")
                assertEquals(catalog.recordCount, db.normativeDao().installedActCount())
                assertEquals(catalog.recordCount, db.normativeDao().installedActSearchCount())
                assertEquals(expectedTexts, db.normativeDao().fullTextCount())
                assertEquals(expectedTexts, db.normativeDao().fullTextSearchCount())
                assertEquals(expectedLinks, db.normativeDao().infractionNormLinkCount())
                assertEquals(ctb.recordCount, db.ctbDao().observeAll().first().size)
                assertEquals(415, db.infractionDao().observeAll().first().size)
                assertNotNull(db.infractionDao().findByCode("516-91"))
                assertTrue(db.ctbDao().searchFts("habilitação").first().any { it.id == "art-162" })

                val changedId = "contran-resolucao-2026-1031"
                val unchangedId = "contran-resolucao-2022-985"
                val normative = OfflineNormativeRepository(db.normativeDao())
                val original = requireNotNull(db.normativeDao().findFullTextByActId(changedId))
                val unchanged = requireNotNull(db.normativeDao().findFullTextByActId(unchangedId))
                val originalLinks = db.normativeDao().findLinksForInfraction("516-91")
                assertTrue(originalLinks.any { it.actId == changedId })
                assertTrue(originalLinks.any { it.actId == unchangedId })
                assertTrue(normative.search("etilômetro").first().any { it.id == changedId })
                assertEquals(original.text, normative.findById(changedId)?.fullText)

                // A synthetic fixture, never an approved legal source.
                phase("fixture:candidate")
                val records = catalog.records.map { record ->
                    if (record.id == changedId) record.copy(subject = record.subject + " integfixturexyz")
                    else record
                }
                val sha = CanonicalJson.sha256Upper(
                    CanonicalJson.encode(records.map(NormativeUpdateRecord::toMap))
                )
                val candidate = catalog.copy(
                    version = catalog.verifiedAt + "-norms-" + sha.take(12).lowercase(),
                    contentSha256 = sha,
                    records = records,
                )
                NormativeUpdateCodec.validate(candidate).requireValid("Fixture")
                val diff = NormativeUpdateCodec.diff(catalog, candidate)
                assertEquals(1, diff.changed)
                val store = GenerationStore(isolated)
                val repo = SafeNormativeUpdateRepository(isolated, db, store = store)
                repo.bootstrap()
                assertEquals(catalog.version, store.state(UpdateDataset.NORMATIVE_CATALOG).activeVersion)
                store.stageApprovedCandidate(
                    dataset = UpdateDataset.NORMATIVE_CATALOG,
                    version = candidate.version,
                    json = candidate.toJson(),
                    manifest = GenerationManifest.approvedCandidate(
                        dataset = UpdateDataset.NORMATIVE_CATALOG,
                        version = candidate.version,
                        parserVersion = NormativeUpdateCodec.PARSER_VERSION,
                        generatedAt = candidate.generatedAt,
                        verifiedAt = candidate.verifiedAt,
                        contentSha256 = sha,
                        recordCount = candidate.recordCount,
                        baseVersion = catalog.version,
                        sources = emptyList(),
                        validationCodes = listOf("TEST_FIXTURE_ONLY"),
                        diff = diff,
                    ),
                    checkedAt = candidate.verifiedAt,
                    diff = diff,
                    message = "Test-only controlled candidate",
                )

                phase("fixture:promotion")
                // Interruption after Room commit and before pointer update.
                assertEquals(candidate.version, SafeDatasetPromoter(db, isolated).promote(
                    UpdateDataset.NORMATIVE_CATALOG, candidate.toJson()
                ))
                assertEquals(catalog.version, store.state(UpdateDataset.NORMATIVE_CATALOG).activeVersion)
                db.close()
                db = open(name)
                val recovered = GenerationStore(isolated)
                val recoveredRepo = SafeNormativeUpdateRepository(isolated, db, store = recovered)
                recoveredRepo.bootstrap()
                val state = recovered.state(UpdateDataset.NORMATIVE_CATALOG)
                assertEquals(UpdateStatus.APPLIED, state.status)
                assertEquals(candidate.version, state.activeVersion)
                assertEquals(catalog.version, state.previousVersion)
                assertEquals(candidate.version, db.normativeDao().getDatasetVersion("normative-catalog"))
                assertEquals(candidate.recordCount, db.normativeDao().installedActSearchCount())
                assertNull(db.normativeDao().findFullTextByActId(changedId))
                assertEquals(unchanged, db.normativeDao().findFullTextByActId(unchangedId))
                assertFalse(db.normativeDao().findLinksForInfraction("516-91").any { it.actId == changedId })
                assertTrue(db.normativeDao().findLinksForInfraction("516-91").any { it.actId == unchangedId })
                assertTrue(OfflineNormativeRepository(db.normativeDao()).search("integfixturexyz").first()
                    .any { it.id == changedId })

                val invalid = candidate.copy(contentSha256 = "0".repeat(64))
                try {
                    SafeDatasetPromoter(db, isolated).promote(UpdateDataset.NORMATIVE_CATALOG, invalid.toJson())
                    fail("Tampered snapshot was accepted")
                } catch (_: IllegalArgumentException) {
                    assertEquals(candidate.version, db.normativeDao().getDatasetVersion("normative-catalog"))
                    assertEquals(candidate.version, recovered.state(UpdateDataset.NORMATIVE_CATALOG).activeVersion)
                }

                phase("fixture:rollback")
                recoveredRepo.rollback(UpdateDataset.NORMATIVE_CATALOG)
                assertEquals(UpdateStatus.ROLLED_BACK, recovered.state(UpdateDataset.NORMATIVE_CATALOG).status)
                assertEquals(catalog.version, recovered.state(UpdateDataset.NORMATIVE_CATALOG).activeVersion)
                assertEquals(expectedTexts, db.normativeDao().fullTextCount())
                assertEquals(expectedTexts, db.normativeDao().fullTextSearchCount())
                assertEquals(expectedLinks, db.normativeDao().infractionNormLinkCount())
                assertEquals(original, db.normativeDao().findFullTextByActId(changedId))
                assertEquals(originalLinks, db.normativeDao().findLinksForInfraction("516-91"))
                assertTrue(OfflineNormativeRepository(db.normativeDao()).search("integfixturexyz").first().isEmpty())
            } finally {
                db.close()
                context.deleteDatabase(name)
                root.deleteRecursively()
            }
        }
    }

    @Test
    fun auditedDouPdfsRenderFromVerifiedOfflineCache() = runBlocking {
        val testAssets = InstrumentationRegistry.getInstrumentation().context.assets
        val root = File(context.cacheDir, "dou-integration-" + UUID.randomUUID()).apply { mkdirs() }
        val isolated = object : ContextWrapper(context) {
            override fun getCacheDir(): File = root
        }
        val app = context.applicationContext as EnquadraApplication
        try {
            val cache = File(root, "official-pdfs").apply { mkdirs() }
            for (number in listOf(382, 968, 1064)) {
                phase("fixture:dou-" + number)
                val act = requireNotNull(
                    app.container.normativeRepository.findById("senatran-portaria-2026-" + number)
                )
                val publication = requireNotNull(act.auditedDouPublication())
                val cacheKey = MessageDigest.getInstance("SHA-256")
                    .digest(publication.pdfUrl.toByteArray(Charsets.UTF_8))
                    .joinToString("") { "%02x".format(it) }
                val fixture = File(cache, "official-" + cacheKey + ".pdf")
                testAssets.open("audited-dou/" + number + ".pdf").use { input ->
                    fixture.outputStream().use { output -> input.copyTo(output) }
                }
                assertTrue(matchesAuditedDouHash(fixture, publication.sha256))
                val result = loadOfficialPdfPage(isolated, publication.pdfUrl, 0)
                try {
                    assertEquals(fixture, result.file)
                    assertEquals(1, result.pageCount)
                    assertEquals(0, result.pageIndex)
                    assertTrue(result.bitmap.width > 0 && result.bitmap.height > 0)
                    val colors = mutableSetOf<Int>()
                    for (y in 0 until result.bitmap.height step 17) {
                        for (x in 0 until result.bitmap.width step 17) {
                            colors.add(result.bitmap.getPixel(x, y))
                        }
                    }
                    assertTrue("Rendered DOU page has no visible content: " + number, colors.size > 1)
                } finally {
                    result.bitmap.recycle()
                }
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun missingLinksRebuildIndependentlyAndMbftRestoreReattachesCompatibleLinks() {
        runBlocking {
            val name = "enquadra-integration-" + UUID.randomUUID().toString() + ".db"
            val db = open(name)
            try {
                install(db)
                val dao = db.normativeDao()
                val original = dao.findLinksForInfraction("516-91")
                val count = dao.infractionNormLinkCount()
                val textCount = dao.fullTextCount()
                val fullTextVersion = dao.getDatasetVersion("normative-fulltext")
                assertTrue(count > 0)
                assertTrue(original.isNotEmpty())
                db.withTransaction {
                    dao.clearInfractionNormLinks()
                    dao.clearDatasetMetadata("infraction-norm-links")
                }
                assertEquals(0, dao.infractionNormLinkCount())
                NormativeFullTextAssetImporter(context, db).importIfAvailable()
                assertEquals(count, dao.infractionNormLinkCount())
                assertEquals(original, dao.findLinksForInfraction("516-91"))
                assertEquals(textCount, dao.fullTextCount())
                assertEquals(fullTextVersion, dao.getDatasetVersion("normative-fulltext"))

                phase("fixture:mbft-restore")
                val mbft = asset("mbft/infractions.json")
                val version = JSONObject(mbft).getString("version")
                assertEquals(version, SafeDatasetPromoter(db, context).promote(UpdateDataset.MBFT, mbft))
                assertEquals(415, db.infractionDao().observeAll().first().size)
                assertEquals(count, dao.infractionNormLinkCount())
                assertEquals(original, dao.findLinksForInfraction("516-91"))
                assertEquals(textCount, dao.fullTextCount())
            } finally {
                db.close()
                context.deleteDatabase(name)
            }
        }
    }
}

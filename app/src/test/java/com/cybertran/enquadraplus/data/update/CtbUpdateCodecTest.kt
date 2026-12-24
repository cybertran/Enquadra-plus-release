package com.cybertran.enquadraplus.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CtbUpdateCodecTest {

    @Test
    fun parserIgnoresRevokedStrikeTextAndKeepsAnnex() {
        val html = """
            <html><body>
              <h2>CAPÍTULO I</h2>
              <p>Art. 1º Texto vigente.</p>
              <p><s>Art. 2º Texto revogado.</s></p>
              <p>Art. 3º Outro texto vigente.</p>
              <div>ANEXO I</div>
              <div>DOS CONCEITOS E DEFINIÇÕES</div>
              <div>ACOSTAMENTO - parte da via.</div>
              <div>VIADUTO - obra de arte.</div>
            </body></html>
        """.trimIndent()

        val records = CtbHtmlParser.parse(html)

        assertEquals(listOf("art-1", "art-3", "anexo-i"), records.map { it.id })
        assertFalse(records.joinToString("\n") { it.text }.contains("Texto revogado"))
        assertTrue(records.last().text.contains("ACOSTAMENTO -"))
    }

    @Test
    fun parserSeparatesVetoedArticle67BWithoutMisreadingInternalReference() {
        val html = """
            <p>CAPÍTULO III-A</p>
            <p>Art. 67-A. Disposição do capítulo.</p>
            <p>§ 8o (VETADO). (Incluído Lei nº 12.619, de 2012)</p>
            <p>Art 67-B. (VETADO).</p>
            <p>(Incluído Lei nº 12.619, de 2012)</p>
            <p>(Vigência)</p>
            <p>Art. 67-C. Regras de direção.</p>
            <p>Art 67-B. citado como referência histórica.</p>
            <p>ANEXO I</p>
            <p>DOS CONCEITOS E DEFINIÇÕES</p>
            <p>ACOSTAMENTO - parte da via.</p>
            <p>VIADUTO - obra de arte.</p>
        """.trimIndent()
        val records = CtbHtmlParser.parse(html)
        assertEquals(listOf("art-67-a", "art-67-b", "art-67-c", "anexo-i"),
            records.map { it.id })
        assertFalse(records[0].text.contains("67-B"))
        assertTrue(records[0].text.contains("§ 8o (VETADO)"))
        assertTrue(records[1].text.startsWith("Art. 67-B. (VETADO)."))
        assertTrue(records[1].text.contains("Lei nº 12.619, de 2012"))
        assertEquals("CAPÍTULO III-A", records[1].chapter)
        assertTrue(records[2].text.contains("Art 67-B. citado"))
    }

    @Test
    fun transitionBlocksAnyUnexplainedRemoval() {
        val report = CtbUpdateCodec.validateDiff(
            UpdateDiff(
                activeCount = 391,
                candidateCount = 390,
                added = 0,
                changed = 1,
                removed = 1,
            ),
        )

        assertFalse(report.isValid)
        assertTrue(report.issues.any { it.code == "ctb.unexplained_removal" })
    }
}

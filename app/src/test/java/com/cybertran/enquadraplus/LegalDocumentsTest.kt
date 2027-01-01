// SPDX-License-Identifier: LicenseRef-EPIL-1.0
package com.cybertran.enquadraplus

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegalDocumentsTest {
    private val root = if (File("app/src/main").isDirectory) File(".") else File("..")
    private fun File.utf8() = readText(Charsets.UTF_8).replace("\r\n", "\n")

    @Test
    fun offlineCopiesMatchPublishedDocuments() {
        for ((doc, asset) in listOf("PRIVACY.md" to "notice.txt", "TERMS.md" to "terms.txt")) {
            val text = File(root, doc).utf8()
            assertEquals(text, File(root, "app/src/main/assets/privacy/$asset").utf8())
            assertTrue(text.contains("https://enquadramais.com.br/responsavel.html"))
            assertTrue(text.contains("privacidade@enquadramais.com.br"))
            assertTrue(text.contains("suporte@enquadramais.com.br"))
            assertTrue(text.contains("contato@enquadramais.com.br"))
            assertFalse(text.contains("1010maike@gmail.com"))
            assertFalse(text.contains("cybertran@proton.me"))
        }
    }

    @Test
    fun termsPreserveHistoricalLicense() {
        val text = File(root, "TERMS.md").utf8()
        assertTrue(text.contains("Apache 2.0"))
        assertTrue(text.contains("EPIL-1.0"))
        assertTrue(text.contains("EPIL-1.1"))
        assertTrue(text.contains("prevalece o texto integral"))
        assertTrue(text.contains("0.3.0-beta.2"))
    }
}

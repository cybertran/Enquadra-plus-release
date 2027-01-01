// SPDX-License-Identifier: LicenseRef-EPIL-1.0
package com.cybertran.enquadraplus

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LicenseAssetsTest {
    private val root = if (File("app/src/main").isDirectory) File(".") else File("..")
    private val assets = File(root, "app/src/main/assets/licenses")

    private fun File.utf8() = readText(Charsets.UTF_8).replace("\r\n", "\n")

    @Test
    fun projectLicenseMatchesApprovedText() {
        val license = File(root, "LICENSE").utf8()
        val hash = MessageDigest.getInstance("SHA-256").digest(license.toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertEquals("9ba2ad0303c6652a713aef675e431ea64b68eee0ca872fdae4d33e86a08b1e2c", hash)
        assertEquals(license, File(assets, "EPIL-1.1.txt").utf8())
        val historical = File(root, "docs/licencas/EPIL-1.0.txt").utf8()
        val historicalHash = MessageDigest.getInstance("SHA-256").digest(historical.toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertEquals("cd63d04a77f62937d78f3b5bb557660bcdf992aea838a1d4a4467fdf5ec13ec0", historicalHash)
        assertEquals(historical, File(assets, "EPIL-1.0.txt").utf8())
    }

    @Test
    fun includesAttributionAndEveryTrackedLicense() {
        val group = File(root, "LICENSES")
        val notices = File(assets, "THIRD_PARTY.txt").utf8()
        listOf("Apache-2.0.txt", "jsoup-MIT.txt", "desugar-GPL-2.0-with-classpath.txt", "NOTICES.txt")
            .forEach { assertTrue(it, File(group, it).isFile) }
        val texts = requireNotNull(group.listFiles()).filter { it.extension == "txt" }
        for (file in texts) {
            val original = file.utf8().trimEnd()
            assertTrue(file.name, original.isNotBlank() && notices.contains(original))
        }
    }
}

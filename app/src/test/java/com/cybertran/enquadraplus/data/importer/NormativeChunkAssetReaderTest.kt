package com.cybertran.enquadraplus.data.importer

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.util.zip.GZIPOutputStream
import org.junit.Assert.*
import org.junit.Test

class NormativeChunkAssetReaderTest {
    private val raw = """{"catalogVersion":"fixture","records":[]}""".toByteArray()
    private val gzip = ByteArrayOutputStream().let { buffer ->
        GZIPOutputStream(buffer).use { it.write(raw) }
        buffer.toByteArray()
    }
    private val filename = "chunk-00.json.gz"
    private val path = "norms/fulltext/" + filename

    @Test
    fun originalGzipIsDecoded() {
        val calls = mutableListOf<String>()
        assertArrayEquals(raw, readNormativeChunk(filename) {
            calls.add(it)
            ByteArrayInputStream(gzip)
        })
        assertEquals(listOf(path), calls)
    }

    @Test
    fun missingGzipUsesAaptJsonRepresentation() {
        val calls = mutableListOf<String>()
        assertArrayEquals(raw, readNormativeChunk(filename) {
            calls.add(it)
            if (it == path) throw FileNotFoundException(it)
            ByteArrayInputStream(raw)
        })
        assertEquals(listOf(path, path.removeSuffix(".gz")), calls)
    }

    @Test
    fun corruptGzipNeverFallsBack() {
        val calls = mutableListOf<String>()
        try {
            readNormativeChunk(filename) {
                calls.add(it)
                ByteArrayInputStream(raw)
            }
            fail("Corrupt gzip accepted")
        } catch (_: IOException) {
            assertEquals(listOf(path), calls)
        }
    }

    @Test
    fun missingBothRepresentationsFails() {
        val calls = mutableListOf<String>()
        try {
            readNormativeChunk(filename) {
                calls.add(it)
                throw FileNotFoundException(it)
            }
            fail("Missing chunk accepted")
        } catch (_: FileNotFoundException) {
            assertEquals(listOf(path, path.removeSuffix(".gz")), calls)
        }
    }

    @Test
    fun unsafeFilenameNeverOpened() {
        try {
            readNormativeChunk("../chunk-00.json.gz") { error("Must not open") }
            fail("Unsafe filename accepted")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}

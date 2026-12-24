package com.cybertran.enquadraplus.ui

import android.content.Context
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.util.Locale

/**
 * The municipality/TOM codes and IBGE identifiers originate from Receita
 * Federal's published semicolon-separated dataset (last visible publication:
 * 08/03/2023). Only the official HTTPS host may be contacted.
 */
internal const val TOM_CSV_SOURCE =
    "https://www.gov.br/receitafederal/dados/municipios.csv/@@download/file"
internal const val TOM_CSV_SOURCE_PAGE =
    "https://www.gov.br/receitafederal/dados/municipios.csv/view"
internal const val TOM_PUBLICATION_LABEL = "Arquivo da Receita Federal publicado em 08/03/2023"

internal data class TomMunicipality(
    val tomCode: String,
    val ibgeCode: String,
    val tomName: String,
    val ibgeName: String,
    val uf: String,
)

internal fun normalizeMunicipalitySearch(text: String): String =
    Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase(Locale.ROOT)

internal fun parseOfficialTomCsv(csv: String): List<TomMunicipality> {
    val lines = csv.lineSequence().map { it.trim().removePrefix("\uFEFF") }
        .filter { it.isNotBlank() }.toList()
    require(lines.size >= 5_000) { "Arquivo TOM incompleto." }
    val header = lines.first().split(';')
    require(header.size == 5 && header[0].contains("TOM", ignoreCase = true) &&
        header[1].contains("IBGE", ignoreCase = true)
    ) { "Cabeçalho TOM não reconhecido." }
    val rows = lines.drop(1).mapNotNull { line ->
        val columns = line.split(';')
        require(columns.size == 5) { "Linha TOM com colunas inválidas." }
        val tom = columns[0].trim()
        val ibge = columns[1].trim()
        val uf = columns[4].trim().uppercase(Locale.ROOT)
        val tomName = columns[2].trim()
        val ibgeName = columns[3].trim()
        // The real RFB file has one *nonmunicipal* record:
        // 9707;0;EXTERIOR;;EX. Preserve original file provenance,
        // but never present it as a Brazilian municipality.
        if (tom == "9707" && ibge == "0" &&
            uf == "EX" && tomName == "EXTERIOR" && ibgeName.isBlank()
        ) {
            return@mapNotNull null
        }
        require(tom.matches(Regex("[0-9]{1,5}")) &&
            ibge.matches(Regex("[0-9]{7}")) &&
            uf.matches(Regex("[A-Z]{2}")) &&
            (tomName.isNotBlank() || ibgeName.isNotBlank())
        ) { "Linha TOM com código ou nome inválido." }
        TomMunicipality(tom, ibge, tomName, ibgeName, uf)
    }
    require(rows.size in 5_000..6_000) { "Quantidade TOM incompatível." }
    require(rows.distinctBy { it.tomCode }.size == rows.size) { "Código TOM duplicado." }
    return rows
}

internal fun searchTomMunicipalities(
    rows: List<TomMunicipality>,
    query: String,
    uf: String?,
    limit: Int = 60,
): List<TomMunicipality> {
    if (query.isBlank() && uf == null) return emptyList()
    val q = normalizeMunicipalitySearch(query)
    return rows.asSequence().filter { row ->
        (uf == null || row.uf == uf) &&
            (q.isBlank() ||
                row.tomCode == q ||
                row.ibgeCode == q ||
                normalizeMunicipalitySearch(row.tomName).contains(q) ||
                normalizeMunicipalitySearch(row.ibgeName).contains(q))
    }.sortedWith(compareBy<TomMunicipality>(
        { if (q.isNotBlank() && (it.tomCode == q || it.ibgeCode == q)) 0
            else if (normalizeMunicipalitySearch(it.ibgeName).startsWith(q)) 1
            else 2 },
        { it.uf }, { normalizeMunicipalitySearch(it.ibgeName) },
    )).take(limit).toList()
}

internal class TomMunicipalityRepository(context: Context) {
    private val cache = File(context.applicationContext.filesDir, "tom_municipios_receita.csv")

    fun readCached(): Pair<List<TomMunicipality>, Long>? {
        if (!cache.isFile || cache.length() > 1_000_000L) return null
        return try {
            val rows = parseOfficialTomCsv(cache.readText(Charsets.UTF_8))
            rows to cache.lastModified()
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: java.io.IOException) {
            null
        }
    }

    fun downloadAndCache(): Pair<List<TomMunicipality>, Long> {
        var currentUrl = URL(TOM_CSV_SOURCE)
        repeat(3) { attempt ->
            require(currentUrl.protocol == "https" &&
                currentUrl.host == "www.gov.br" &&
                currentUrl.userInfo == null && currentUrl.port == -1
            ) { "Origem da tabela TOM não autorizada." }
            val connection = currentUrl.openConnection() as HttpURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 12_000
                connection.readTimeout = 20_000
                connection.setRequestProperty("Accept", "text/csv,application/octet-stream,text/plain")
                connection.setRequestProperty("User-Agent", "EnquadraPlus/1 TOM official-data-reader")
                val code = connection.responseCode
                if (code in 300..399) {
                    require(attempt < 2) { "Redirecionamento excessivo." }
                    val location = connection.getHeaderField("Location")
                        ?: error("Origem TOM retornou redirecionamento inválido.")
                    currentUrl = URL(currentUrl, location)
                    return@repeat
                }
                require(code == HttpURLConnection.HTTP_OK) {
                    "Servidor da Receita retornou HTTP $code."
                }
                val out = ByteArrayOutputStream()
                connection.inputStream.use { stream ->
                    val block = ByteArray(8192)
                    while (true) {
                        val n = stream.read(block)
                        if (n < 0) break
                        require(out.size() + n <= 1_000_000) { "Tabela TOM acima do limite seguro." }
                        out.write(block, 0, n)
                    }
                }
                val raw = out.toByteArray()
                // Receita's historical CSV may use Latin-1. Normalize the
                // validated local cache to UTF-8 regardless of source encoding.
                val decoded = try {
                    Charsets.UTF_8.newDecoder().run {
                        onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                        onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                        decode(java.nio.ByteBuffer.wrap(raw)).toString()
                    }
                } catch (_: java.nio.charset.CharacterCodingException) {
                    raw.toString(Charsets.ISO_8859_1)
                }
                val rows = parseOfficialTomCsv(decoded)
                val temporary = File.createTempFile("tom_receita_", ".tmp", cache.parentFile)
                try {
                    FileOutputStream(temporary).use {
                        it.write(decoded.toByteArray(Charsets.UTF_8))
                        it.fd.sync()
                    }
                    check(temporary.renameTo(cache)) { "Não foi possível salvar a base TOM." }
                } finally {
                    temporary.delete()
                }
                return rows to cache.lastModified()
            } finally {
                connection.disconnect()
            }
        }
        error("Tabela TOM não pôde ser obtida.")
    }
}

package com.cybertran.enquadraplus.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.net.ssl.HttpsURLConnection

class SourceUnavailableException(
    message: String,
    cause: Throwable? = null,
) : IOException(message, cause)

/**
 * Technical-only diagnostic labels. They never trigger a fallback domain,
 * override TLS verification, or authorize promotion of a normative dataset.
 */
internal object OfficialSourceErrorDiagnostics {
    fun describe(failure: Throwable): String {
        val root = generateSequence(failure) { it.cause }.take(8).last()
        return when (root) {
            is java.net.SocketTimeoutException ->
                "Tempo esgotado ao comunicar com a fonte oficial."
            is java.net.UnknownHostException ->
                "Não foi possível resolver o endereço da fonte oficial (DNS)."
            is javax.net.ssl.SSLException ->
                "Falha na conexão HTTPS/TLS com a fonte oficial."
            is java.net.SocketException ->
                "Conexão interrompida durante a consulta (SocketException)."
            else -> Regex("""^Fonte oficial respondeu HTTP (\d{3})\.?$""")
                .matchEntire(root.message.orEmpty())
                ?.let { "Fonte oficial respondeu HTTP ${it.groupValues[1]}." }
                ?: "Falha de transporte (${root::class.java.simpleName})."
        }
    }
}

// Diagnostic evidence includes the approved endpoint host and standardized
// failure type for each attempt, never HTTP response bodies or credentials.
internal suspend fun fetchOfficialWithRetries(
    spec: OfficialSourceSpec,
    attemptFetch: (OfficialSourceSpec, String) -> OfficialFetchResult,
    pause: suspend (Long) -> Unit,
): OfficialFetchResult {
    val retryUrls = OfficialSourcePolicy.retryUrls(spec)
    val failures = mutableListOf<String>()
    var lastError: IOException? = null
    repeat(3) { attempt ->
        val url = retryUrls[attempt % retryUrls.size]
        try {
            return attemptFetch(spec, url)
        } catch (error: IOException) {
            lastError = error
            failures += "${java.net.URI(url).host}: ${OfficialSourceErrorDiagnostics.describe(error)}"
            if (attempt < 2) pause((1L shl attempt) * 1_000L)
        }
    }
    throw SourceUnavailableException(
        "Tentativas HTTPS (3): " + failures.joinToString(" | "),
        lastError,
    )
}

class OfficialSourceClient {

    suspend fun fetch(spec: OfficialSourceSpec): OfficialFetchResult =
        withContext(Dispatchers.IO) {
            fetchOfficialWithRetries(spec, ::fetchOnce) { delay(it) }
        }

    private fun fetchOnce(
        spec: OfficialSourceSpec,
        sourceUrl: String,
    ): OfficialFetchResult {
        var currentUrl = sourceUrl
        OfficialSourcePolicy.validate(currentUrl, spec.kind)

        repeat(MAX_REDIRECTS + 1) { redirectIndex ->
            val connection = openConnection(currentUrl, spec.acceptedContentTypes)
            try {
                val status = connection.responseCode

                if (status in REDIRECT_CODES) {
                    require(redirectIndex < MAX_REDIRECTS) {
                        "Fonte oficial excedeu o limite de redirecionamentos."
                    }
                    val location = connection.getHeaderField("Location")
                        ?: throw SourceUnavailableException(
                            "Fonte oficial redirecionou sem informar destino.",
                        )
                    currentUrl = OfficialSourcePolicy.resolveRedirect(
                        currentUrl = currentUrl,
                        location = location,
                        kind = spec.kind,
                    )
                    return@repeat
                }

                if (status != HttpURLConnection.HTTP_OK) {
                    throw SourceUnavailableException(
                        "Fonte oficial respondeu HTTP $status.",
                    )
                }

                OfficialSourcePolicy.validate(currentUrl, spec.kind)

                val contentType = connection.contentType.orEmpty()
                val mediaType = contentType.substringBefore(';').trim().lowercase()
                require(mediaType in spec.acceptedContentTypes) {
                    "Tipo de conteúdo inesperado na fonte oficial: $contentType"
                }

                val declaredSize = connection.contentLengthLong
                require(declaredSize <= spec.maxBytes || declaredSize < 0) {
                    "Fonte oficial excede o limite de tamanho configurado."
                }

                val bytes = connection.inputStream.use { input ->
                    val output = ByteArrayOutputStream(
                        if (declaredSize in 1..spec.maxBytes.toLong()) {
                            declaredSize.toInt()
                        } else {
                            32 * 1024
                        },
                    )
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        require(total <= spec.maxBytes) {
                            "Fonte oficial excedeu o limite de tamanho durante o download."
                        }
                        output.write(buffer, 0, read)
                    }
                    output.toByteArray()
                }

                require(bytes.size >= spec.minBytes) {
                    "Fonte oficial menor que o mínimo esperado: ${bytes.size} bytes."
                }

                return OfficialFetchResult(
                    requestedUrl = spec.url,
                    finalUrl = currentUrl,
                    contentType = contentType,
                    bytes = bytes,
                    sha256 = CanonicalJson.sha256Upper(bytes),
                )
            } finally {
                connection.disconnect()
            }
        }

        throw SourceUnavailableException("Redirecionamento oficial não resolvido.")
    }

    private fun openConnection(
        url: String,
        acceptedContentTypes: Set<String>,
    ): HttpsURLConnection =
        (URL(url).openConnection() as HttpsURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            useCaches = false
            requestMethod = "GET"
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty(
                "Accept",
                acceptedContentTypes.joinToString(","),
            )
            setRequestProperty("Accept-Language", "pt-BR,pt;q=0.9")
            setRequestProperty("Connection", "close")
        }

    private companion object {
        // Planalto's F5 BIG-IP WAF resets connections with non-browser User-Agent strings.
        // Keep browser-compatible tokens while still identifying EnquadraPlus.
        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 EnquadraPlus/0.7"
        const val CONNECT_TIMEOUT_MS = 20_000
        const val READ_TIMEOUT_MS = 60_000
        const val MAX_REDIRECTS = 3
        val REDIRECT_CODES = setOf(
            HttpURLConnection.HTTP_MOVED_PERM,
            HttpURLConnection.HTTP_MOVED_TEMP,
            HttpURLConnection.HTTP_SEE_OTHER,
            307,
            308,
        )
    }
}

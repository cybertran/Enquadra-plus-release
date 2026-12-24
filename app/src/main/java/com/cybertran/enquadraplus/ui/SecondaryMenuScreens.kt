package com.cybertran.enquadraplus.ui

import android.Manifest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.TextButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.AlertDialog
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cybertran.enquadraplus.R
import com.cybertran.enquadraplus.ui.theme.AppThemePreference
import com.cybertran.enquadraplus.data.feedback.FeedbackContextProvider
import com.cybertran.enquadraplus.data.update.UpdateNotificationManager
import com.cybertran.enquadraplus.ui.update.AppUpdateStatus
import com.cybertran.enquadraplus.ui.update.AppUpdateViewModel

private const val PROJECT_URL = "https://github.com/cybertran/Enquadra-plus-release"
internal const val FEEDBACK_URL = "https://docs.google.com/forms/d/e/1FAIpQLSeenUB00lPbYq6ZNpTIyhNB7gyvQukRtnal9_J6egMlAlPDUg/viewform"
internal const val FEEDBACK_CONTEXT_ENTRY = "entry.1546345396"
internal const val SUPPORT_EMAIL = "suporte@enquadramais.com.br"
internal const val CONTACT_EMAIL = "contato@enquadramais.com.br"
internal const val PRIVACY_EMAIL = "privacidade@enquadramais.com.br"
internal const val RESPONSIBLE_URL = "https://enquadramais.com.br/responsavel.html"

@Composable
fun AppSettingsScreen(
    contentPadding: PaddingValues,
    onOpenUpdates: () -> Unit,
    themePreference: AppThemePreference,
    onThemePreferenceChange: (AppThemePreference) -> Unit,
) {
    val context = LocalContext.current
    fun notificationPermissionGranted(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    var permissionGranted by remember { mutableStateOf(notificationPermissionGranted()) }
    var notificationsAllowed by remember {
        mutableStateOf(UpdateNotificationManager.notificationsAllowed(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted || notificationPermissionGranted()
        notificationsAllowed = UpdateNotificationManager.notificationsAllowed(context)
    }

    SecondaryScreen(contentPadding = contentPadding) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Aparência",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                listOf(
                    AppThemePreference.SYSTEM to "Padrão do sistema",
                    AppThemePreference.LIGHT to "Claro",
                    AppThemePreference.DARK to "Escuro",
                ).forEach { (preference, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = themePreference == preference,
                                role = Role.RadioButton,
                                onClick = { onThemePreferenceChange(preference) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RadioButton(
                            selected = themePreference == preference,
                            onClick = null,
                        )
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Base jurídica e atualizações",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Verificar e aplicar atualizações validadas do CTB, MBFT e catálogo CONTRAN/SENATRAN.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenUpdates,
                ) {
                    Text("Gerenciar atualizações")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Alertas de atualização",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = when {
                        notificationsAllowed ->
                            "Ativados. O app pode avisar quando uma candidata normativa validada estiver pronta para sua decisão."
                        permissionGranted ->
                            "A permissão foi concedida, mas as notificações do aplicativo estão desativadas nas configurações do Android."
                        else ->
                            "Desativados. O app continua verificando as fontes oficiais sem enviar alertas."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !permissionGranted
                ) {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                    ) {
                        Text("Permitir alertas")
                    }
                }
                Text(
                    text = "O alerta nunca aplica uma atualização automaticamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun AboutAppScreen(
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val packageInfo = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    var showFeedback by remember { mutableStateOf(false) }
    var includeDiagnostics by remember { mutableStateOf(false) }
    var openingFeedback by remember { mutableStateOf(false) }
    var feedbackError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showFeedback) {
        AlertDialog(
            onDismissRequest = { if (!openingFeedback) showFeedback = false },
            title = { Text("Enviar feedback") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("O formulário é aberto no Google Forms. Não inclua dados de pessoas fiscalizadas.")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includeDiagnostics, enabled = !openingFeedback,
                            onCheckedChange = { includeDiagnostics = it })
                        Text("Incluir diagnóstico técnico (UUID aleatório da instalação e versão).")
                    }
                    Text("Se marcado, esses dados entram na URL ao abrir o formulário, antes do envio da resposta.",
                        style = MaterialTheme.typography.bodySmall)
                    if (feedbackError) Text("Não foi possível abrir o formulário. Tente novamente.",
                        color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                TextButton(enabled = !openingFeedback, onClick = {
                    val include = includeDiagnostics
                    openingFeedback = true
                    feedbackError = false
                    scope.launch {
                        try {
                            val url = withContext(Dispatchers.IO) {
                                FeedbackContextProvider.feedbackUrl(FEEDBACK_URL, FEEDBACK_CONTEXT_ENTRY, include) {
                                    FeedbackContextProvider.diagnosticPayload(
                                        FeedbackContextProvider.installationId(context),
                                        packageInfo.versionName ?: "não informada",
                                        packageInfo.versionCodeCompat(),
                                    )
                                }
                            }
                            uriHandler.openUri(url)
                            showFeedback = false
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            feedbackError = true
                        } finally {
                            openingFeedback = false
                        }
                    }
                }) { Text("Abrir formulário") }
            },
            dismissButton = {
                TextButton(enabled = !openingFeedback, onClick = { showFeedback = false }) { Text("Cancelar") }
            },
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AboutBrandHeader(packageInfo)
        }

        item {
            InfoCard(
                symbol = "ⓘ",
                title = "Sobre o Enquadra+",
                body = "Aplicativo Android de apoio à consulta e fiscalização de trânsito, com conteúdo estruturado a partir de fontes públicas oficiais.",
            )
        }

        item {
            InfoCard(
                symbol = "↗",
                title = "Finalidade",
                body = "Reduzir consultas manuais e reunir, em um fluxo rápido, infrações, CTB, MBFT, normas e ferramentas operacionais. As consultas principais permanecem disponíveis localmente no dispositivo.",
            )
        }

        item {
            InfoCard(
                symbol = "✎",
                title = "Feedback",
                body = "Envie uma sugestão, relate um problema ou informe conteúdo incorreto. O diagnóstico técnico é opcional.",
                onClick = {
                    includeDiagnostics = false
                    feedbackError = false
                    showFeedback = true
                },
                actionText = "Enviar feedback",
            )
        }

        item {
            TechnicalInfoCard(
                packageInfo = packageInfo,
                packageName = context.packageName,
            )
        }

        item {
            InfoCard(
                symbol = "✉",
                title = "Suporte técnico",
                body = SUPPORT_EMAIL,
                onClick = { openLegalUri(context, uriHandler, "mailto:$SUPPORT_EMAIL") },
                actionText = "Enviar e-mail",
            )
        }

        item(key = "about-documents") { LegalDocuments() }
        item(key = "about-licenses") { LicenseInfo() }

        item {
            InfoCard(
                symbol = "§",
                title = "Bases oficiais",
                body = "Conteúdo baseado em documentos oficiais de trânsito. Consulte a origem das informações nas fichas e verifique atualizações em Configurações.",
            )
        }
    }
}

@Composable
fun VersionInfoScreen(
    contentPadding: PaddingValues,
    appUpdateViewModel: AppUpdateViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val packageInfo = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    val updateState by appUpdateViewModel.state.collectAsStateWithLifecycle()
    val installedVersionCode = packageInfo.versionCodeCompat()

    SecondaryScreen(contentPadding = contentPadding) {
        InfoCard(
            symbol = "v",
            title = "Versão instalada",
            body = buildString {
                append(packageInfo.versionName ?: "Não informada")
                append("\nBuild ")
                append(installedVersionCode)
            },
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CardTitle(
                    symbol = "↻",
                    title = "Atualização do aplicativo",
                )
                HorizontalDivider()

                Text(
                    text = when (updateState.status) {
                        AppUpdateStatus.IDLE ->
                            "Consulte a versão oficial disponível."
                        AppUpdateStatus.CHECKING ->
                            "Consultando…"
                        AppUpdateStatus.UP_TO_DATE ->
                            "Você está na versão oficial consultada (" +
                                (updateState.release?.versionName ?: "não informada") + ")."
                        AppUpdateStatus.NOT_CONFIRMED ->
                            "A versão oficial consultada (" +
                                (updateState.release?.versionName ?: "não informada") +
                                ") é anterior à instalada."
                        AppUpdateStatus.UPDATE_AVAILABLE ->
                            "Nova versão disponível: " +
                                (updateState.release?.versionName ?: "versão mais recente") + "."
                        AppUpdateStatus.ERROR ->
                            "Não foi possível consultar a versão oficial."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )

                when (updateState.status) {
                    AppUpdateStatus.UPDATE_AVAILABLE -> {
                        val release = updateState.release
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = release != null,
                            onClick = {
                                release?.let { uriHandler.openUri(it.apkUrl) }
                            },
                        ) {
                            Text("Baixar atualização")
                        }
                    }
                    AppUpdateStatus.CHECKING -> {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false,
                            onClick = {},
                        ) {
                            Text("Verificando…")
                        }
                    }
                    else -> {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                appUpdateViewModel.checkNow(installedVersionCode)
                            },
                        ) {
                            Text(
                                if (updateState.status == AppUpdateStatus.ERROR) {
                                    "Tentar novamente"
                                } else {
                                    "Verificar atualização"
                                },
                            )
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun DeveloperInfoScreen(
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    SecondaryScreen(contentPadding = contentPadding) {
        InfoCard(
            symbol = "●",
            title = "Desenvolvimento",
            body = "Projeto independente Enquadra+.\n$SUPPORT_EMAIL",
            onClick = { openLegalUri(context, uriHandler, "mailto:$SUPPORT_EMAIL") },
            actionText = "Enviar e-mail de suporte",
        )
        InfoCard(
            symbol = "ⓘ",
            title = "Identificação e contato",
            body = "Informações institucionais e canais oficiais.",
            onClick = { openLegalUri(context, uriHandler, RESPONSIBLE_URL) },
            actionText = "Consultar responsável",
        )
        InfoCard(
            symbol = "</>",
            title = "Projeto",
            body = "Código-fonte, histórico de versões e documentação do Enquadra+.",
            onClick = {
                uriHandler.openUri(PROJECT_URL)
            },
            actionText = "Abrir repositório no GitHub",
        )
    }
}

@Composable
private fun AboutBrandHeader(
    packageInfo: PackageInfo,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier.size(92.dp),
            shape = RoundedCornerShape(24.dp),
            color = colorResource(R.color.enquadra_launcher_background),
            tonalElevation = 4.dp,
            shadowElevation = 4.dp,
        ) {
            Image(
                painter = painterResource(R.drawable.enquadra_launcher_art),
                contentDescription = "Ícone do Enquadra+",
                modifier = Modifier
                    .fillMaxSize(),
            )
        }

        Text(
            text = "Enquadra+",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Consulta prática de trânsito",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Versão ${packageInfo.versionName ?: "—"} • Build ${packageInfo.versionCodeCompat()}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun TechnicalInfoCard(
    packageInfo: PackageInfo,
    packageName: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CardTitle(
                symbol = "⚙",
                title = "Informações técnicas",
            )
            HorizontalDivider()

            TechnicalRow(
                label = "Versão",
                value = packageInfo.versionName ?: "—",
            )
            TechnicalRow(
                label = "Build",
                value = packageInfo.versionCodeCompat().toString(),
            )
            TechnicalRow(
                label = "Pacote",
                value = packageName,
            )
            TechnicalRow(
                label = "Ano",
                value = "2026",
            )
        }
    }
}

@Composable
private fun TechnicalRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.padding(start = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun SecondaryScreen(
    contentPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    body: String,
    symbol: String? = null,
    onClick: (() -> Unit)? = null,
    actionText: String? = null,
) {
    val modifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CardTitle(
                symbol = symbol,
                title = title,
            )
            HorizontalDivider()
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (actionText != null) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun CardTitle(
    symbol: String?,
    title: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (symbol != null) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Suppress("DEPRECATION")
private fun PackageInfo.versionCodeCompat(): Long =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        longVersionCode
    } else {
        versionCode.toLong()
    }

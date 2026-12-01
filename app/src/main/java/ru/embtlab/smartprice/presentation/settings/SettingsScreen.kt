package ru.embtlab.smartprice.presentation.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ru.embtlab.smartprice.BuildConfig
import ru.embtlab.smartprice.presentation.settings.components.SettingsItemRow
import ru.embtlab.smartprice.presentation.settings.components.SettingsSection
import ru.embtlab.smartprice.presentation.settings.sheets.SettingsPresetSheet
import ru.embtlab.smartprice.presentation.settings.sheets.SettingsThemeSheet
import ru.embtlab.smartprice.presentation.theme.icons.AppIcons
import ru.embtlab.smartprice.presentation.theme.icons.ArrowBack

private const val PRIVACY_POLICY_URL = "https://java2men.github.io/embtlab-legal/smartprice/index.html"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentSettings by viewModel.settings.collectAsState()
    val uriHandler = LocalUriHandler.current
    var showPresetDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = AppIcons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { innerPadding ->

        if (showPresetDialog) {
            SettingsPresetSheet(
                currentStyle = currentSettings.cardPreset,
                onStyleSelected = {
                    viewModel.onPresetChanged(it)
                    showPresetDialog = false
                },
                onDismiss = { showPresetDialog = false }
            )
        }

        if (showThemeDialog) {
            SettingsThemeSheet(
                currentTheme = currentSettings.themeMode,
                onThemeSelected = {
                    viewModel.onThemeModeChanged(it)
                    showThemeDialog = false
                },
                onDismiss = { showThemeDialog = false }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                SettingsSection(title = "Быстрый ввод") {
                    SettingsItemRow(
                        title = "Голосовой ввод",
                        subtitle = "Кнопка диктовки параметров товара",
                        trailing = {
                            Switch(
                                checked = currentSettings.isVoiceInputEnabled,
                                onCheckedChange = { viewModel.onVoiceInputEnabledChanged(it) }
                            )
                        }
                    )
                    HorizontalDivider()
                    SettingsItemRow(
                        title = "Сканер ценников",
                        subtitle = "Распознавание цены и веса через камеру",
                        trailing = {
                            Switch(
                                checked = currentSettings.isOcrScannerEnabled,
                                onCheckedChange = { viewModel.onOcrScannerEnabledChanged(it) }
                            )
                        }
                    )
                }
            }

            item {
                SettingsSection(title = "Интерфейс сравнения") {
                    SettingsItemRow(
                        title = "Стиль карточек товаров",
                        subtitle = "${currentSettings.cardPreset.title} — ${currentSettings.cardPreset.description}",
                        onClick = { showPresetDialog = true }
                    )
                }
            }

            item {
                SettingsSection(title = "Внешний вид") {
                    SettingsItemRow(
                        title = "Тема оформления",
                        subtitle = currentSettings.themeMode.title,
                        onClick = { showThemeDialog = true }
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider()
                        SettingsItemRow(
                            title = "Динамические цвета (Material You)",
                            subtitle = "Использовать палитру вашей системы",
                            trailing = {
                                Switch(
                                    checked = currentSettings.dynamicColor,
                                    onCheckedChange = { viewModel.onDynamicColorChanged(it) }
                                )
                            }
                        )
                    }
                }
            }

            item {
                SettingsSection(title = "О приложении") {
                    SettingsItemRow(
                        title = "Политика конфиденциальности",
                        subtitle = "Условия обработки данных и разрешений",
                        onClick = {
                            runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) }
                        }
                    )
                    HorizontalDivider()
                    SettingsItemRow(
                        title = "Версия",
                        subtitle = "Версия ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                    )
                    HorizontalDivider()
                    SettingsItemRow(
                        title = "Разработчик",
                        subtitle = "EmbtLab, ${BuildConfig.BUILD_YEAR}"
                    )
                }
            }
        }
    }
}

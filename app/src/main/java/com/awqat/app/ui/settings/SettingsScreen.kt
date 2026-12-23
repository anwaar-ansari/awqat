package com.awqat.app.ui.settings

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.awqat.app.AppContainer
import com.awqat.app.core.model.AwqatWindow
import com.awqat.app.core.prayer.AsrMadhab
import com.awqat.app.core.prayer.City
import com.awqat.app.core.prayer.CityCatalog
import com.awqat.app.core.prayer.PrayerCalculation
import com.awqat.app.core.settings.ReadingMode
import com.awqat.app.ui.components.Kicker
import com.awqat.app.ui.components.ScreenHeading
import java.time.Clock

@Composable
fun SettingsScreen(
    container: AppContainer,
    onOpenSources: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val viewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    settingsRepository = container.settingsRepository,
                    prayerProviderFactory = container.prayerProviderFactory,
                    reminderScheduler = container.reminderScheduler,
                    clock = Clock.systemDefaultZone(),
                )
            }
        },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.useDeviceLocation(context)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.setRemindersEnabled(true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeading(
            kicker = "Settings",
            title = "Make it yours",
            subtitle = "Reading, prayer times, reminders and family mode.",
        )

        // ---- Reading mode -----------------------------------------------------
        Kicker("Reading mode")
        Card {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = state.readingMode == ReadingMode.ESSENTIAL,
                        onClick = { viewModel.setReadingMode(ReadingMode.ESSENTIAL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text("Essential") },
                    )
                    SegmentedButton(
                        selected = state.readingMode == ReadingMode.FULL,
                        onClick = { viewModel.setReadingMode(ReadingMode.FULL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text("Full") },
                    )
                }
                Text(
                    if (state.readingMode == ReadingMode.ESSENTIAL) {
                        "Essential: a short starter set for each window."
                    } else {
                        "Full: every imported entry for the window."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider()
                DisplayToggleRow(
                    label = "Show transliteration",
                    checked = state.display.showTransliteration,
                    onChange = viewModel::setShowTransliteration,
                )
                DisplayToggleRow(
                    label = "Show translation",
                    checked = state.display.showTranslation,
                    onChange = viewModel::setShowTranslation,
                )
                HorizontalDivider()
                DisplayToggleRow(
                    label = "Family mode (children): Essential duas, larger text, no source footers",
                    checked = state.familyMode,
                    onChange = viewModel::setFamilyMode,
                )
            }
        }

        // ---- Location -----------------------------------------------------------
        Kicker("Location")
        Card {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    state.locationLabel ?: "Not set",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    "The timeline anchors to prayer times at your location.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = { showCityPicker = true }) {
                    Text("Choose city")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Use device location", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Reads coarse location once; never leaves the device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.isDeviceMode && state.locationLabel != null,
                        onCheckedChange = { want ->
                            if (want) {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            } else {
                                viewModel.clearLocation()
                            }
                        },
                    )
                }
            }
        }

        // ---- Prayer times -------------------------------------------------------
        Kicker("Prayer times today")
        Card {
            Column(Modifier.padding(16.dp)) {
                if (state.times.isEmpty()) {
                    Text("Choose a city to see today's times.")
                } else {
                    state.times.forEach { (name, value) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text(value, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMethodDialog = true }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Calculation method", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            state.calculation.method.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text("Change →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    "Asr time",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                )
                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = state.calculation.madhab == AsrMadhab.SHAFI,
                        onClick = { viewModel.setAsrMadhab(AsrMadhab.SHAFI) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text("Standard") },
                    )
                    SegmentedButton(
                        selected = state.calculation.madhab == AsrMadhab.HANAFI,
                        onClick = { viewModel.setAsrMadhab(AsrMadhab.HANAFI) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text("Hanafi") },
                    )
                }
                Text(
                    if (state.calculation.madhab == AsrMadhab.HANAFI) {
                        "Hanafi: Asr is calculated later."
                    } else {
                        "Standard: earlier Asr (Shafi, Maliki, Hanbali)."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
        Text(
            "Times are calculated on your device from your location. If your local masjid follows another method or Asr convention, change it above.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // ---- Gentle reminders ---------------------------------------------------
        Kicker("Gentle reminders")
        Card {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Remind me when a window begins", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "One quiet notification per chosen window. No streaks, no guilt — skip any time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.reminders.enabled,
                        onCheckedChange = { want ->
                            if (!want) {
                                viewModel.setRemindersEnabled(false)
                            } else {
                                val needsPermission = Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS,
                                    ) != PackageManager.PERMISSION_GRANTED
                                if (needsPermission) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.setRemindersEnabled(true)
                                }
                            }
                        },
                    )
                }

                if (state.reminders.enabled) {
                    HorizontalDivider()
                    AwqatWindow.timelineOrder.forEach { window ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                window.label,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Switch(
                                checked = window in state.reminders.windows,
                                onCheckedChange = { on -> viewModel.setReminderWindow(window, on) },
                            )
                        }
                    }
                    if (state.locationLabel == null) {
                        Text(
                            "Choose a city above so reminders know when each window starts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        // ---- About & sources ----------------------------------------------------
        Kicker("About")
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenSources),
        ) {
            ListItem(
                headlineContent = { Text("Sources and licences") },
                supportingContent = { Text("OpenDua attribution, licences and versions") },
            )
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            onDismiss = { showCityPicker = false },
            onSelect = { city ->
                viewModel.setCity(city)
                showCityPicker = false
            },
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("Calculation method") },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) { Text("Close") }
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PrayerCalculation.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setCalculationMethod(method)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = state.calculation.method == method,
                                onClick = {
                                    viewModel.setCalculationMethod(method)
                                    showMethodDialog = false
                                },
                            )
                            Text(method.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text(
                        "High-latitude rule: middle of the night for both Fajr and Isha.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun DisplayToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun CityPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (City) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) {
            CityCatalog.cities
        } else {
            CityCatalog.cities.filter {
                "${it.name}, ${it.country}".contains(query, ignoreCase = true)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text("Choose city") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(420.dp),
                ) {
                    items(filtered.size) { index ->
                        val city = filtered[index]
                        ListItem(
                            headlineContent = { Text(city.name) },
                            supportingContent = { Text(city.country) },
                            modifier = Modifier.clickable { onSelect(city) },
                        )
                    }
                }
            }
        },
    )
}

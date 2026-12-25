package io.xavatarlabs.atlaskeys.settings.ui

// Jetpack Compose
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// AtlasKeys
import io.xavatarlabs.atlaskeys.data.KeyboardSettings

// TODO:
// Settings should manage:
// - themes
// - languages
// - layouts
// - preferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    settings: KeyboardSettings,
    onThemeChange: (String) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onHeightChange: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAdvanced by remember { mutableStateOf(false) }

    // Local optimistic state — updates instantly on interaction.
    // LaunchedEffect re-syncs when the repository emits an authoritative value.
    var localSound by remember { mutableStateOf(settings.sound) }
    var localVibration by remember { mutableStateOf(settings.vibration) }
    var localTheme by remember { mutableStateOf(settings.theme) }
    var localHeight by remember { mutableStateOf(settings.height.toFloat()) }

    LaunchedEffect(settings.sound) { localSound = settings.sound }
    LaunchedEffect(settings.vibration) { localVibration = settings.vibration }
    LaunchedEffect(settings.theme) { localTheme = settings.theme }
    LaunchedEffect(settings.height) { localHeight = settings.height.toFloat() }

    // IMPORTANT: do NOT wrap this in remember(...).
    // It must be rebuilt every recomposition so Switch/Slider read live local state.
    val sections = listOf(
        SettingsSection("Appearance", listOf(
            SettingItem.Toggle(
                key = "dark_mode",
                title = "Dark theme",
                subtitle = "Use dark colors across the keyboard",
                checked = localTheme == "DARK",
                onCheckedChange = {
                    localTheme = if (it) "DARK" else "ATLAS"
                    onThemeChange(localTheme)
                },
            ),
            SettingItem.Choice(
                key = "theme",
                title = "Theme",
                subtitle = "Keyboard color scheme",
                options = listOf("ATLAS", "DARK", "LIGHT"),
                selected = localTheme,
                onSelect = {
                    localTheme = it
                    onThemeChange(it)
                },
            ),
        )),
        SettingsSection("Typing", listOf(
            SettingItem.Slider(
                key = "height",
                title = "Keyboard height",
                subtitle = "Height of the keyboard area",
                value = localHeight,
                range = 60f..200f,
                onValueChange = { localHeight = it },
                onValueChangeFinished = { onHeightChange(localHeight.toInt()) },
            ),
        )),
        SettingsSection("Feedback", listOf(
            SettingItem.Toggle(
                key = "sound",
                title = "Sound on keypress",
                subtitle = "Play a click sound when typing",
                checked = localSound,
                onCheckedChange = {
                    localSound = it
                    onSoundChange(it)
                },
            ),
            SettingItem.Toggle(
                key = "vibration",
                title = "Vibration on keypress",
                subtitle = "Haptic feedback when typing",
                checked = localVibration,
                onCheckedChange = {
                    localVibration = it
                    onVibrationChange(it)
                },
            ),
        )),
        SettingsSection("Advanced", listOf(
            SettingItem.Choice(
                key = "language",
                title = "Language",
                subtitle = "Keyboard language",
                options = listOf("English", "Luganda"),
                selected = "English",
                onSelect = { /* TODO */ },
            ),
            SettingItem.Dropdown(
                key = "layout",
                title = "Keyboard layout",
                subtitle = "Key arrangement",
                options = listOf("QWERTY", "AZERTY", "QWERTZ"),
                selected = "QWERTY",
                onSelect = { /* TODO */ },
            ),
            SettingItem.TextInput(
                key = "font_size",
                title = "Font size",
                subtitle = "Label text size on keys",
                value = "16",
                keyboardType = KeyboardType.Number,
                onValueChange = { /* TODO */ },
            ),
            SettingItem.Info(
                key = "about",
                title = "AtlasKeys",
                subtitle = "Version 0.0.0 — built with Compose",
            ),
        )),
    )

    val filtered = sections.map { section ->
        section.copy(items = section.items.filter { item ->
            searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.subtitle.contains(searchQuery, ignoreCase = true)
        })
    }.filter { it.items.isNotEmpty() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top bar
        CenterAlignedTopAppBar(
            title = { Text("Settings", fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
        )

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search settings…") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "No settings match \"$searchQuery\"",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filtered.forEach { section ->
                    item(key = section.title) {
                        SectionHeader(
                            title = section.title,
                            collapsible = section.title == "Advanced",
                            expanded = showAdvanced,
                            onToggle = { showAdvanced = !showAdvanced },
                        )
                    }
                    if (section.title != "Advanced" || showAdvanced) {
                        items(section.items, key = { it.key }) { item ->
                            when (item) {
                                is SettingItem.Toggle -> ToggleRow(item)
                                is SettingItem.Choice -> ChoiceRow(item)
                                is SettingItem.Slider -> SliderRow(item)
                                is SettingItem.Dropdown -> DropdownRow(item)
                                is SettingItem.TextInput -> TextInputRow(item)
                                is SettingItem.Info -> InfoRow(item)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Models ----------

data class SettingsSection(val title: String, val items: List<SettingItem>)

sealed interface SettingItem {
    val key: String
    val title: String
    val subtitle: String

    data class Toggle(
        override val key: String,
        override val title: String,
        override val subtitle: String,
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
    ) : SettingItem

    data class Choice(
        override val key: String,
        override val title: String,
        override val subtitle: String,
        val options: List<String>,
        val selected: String,
        val onSelect: (String) -> Unit,
    ) : SettingItem

    data class Slider(
        override val key: String,
        override val title: String,
        override val subtitle: String,
        val value: Float,
        val range: ClosedFloatingPointRange<Float>,
        val onValueChange: (Float) -> Unit,
        val onValueChangeFinished: () -> Unit,
    ) : SettingItem

    data class Dropdown(
        override val key: String,
        override val title: String,
        override val subtitle: String,
        val options: List<String>,
        val selected: String,
        val onSelect: (String) -> Unit,
    ) : SettingItem

    data class TextInput(
        override val key: String,
        override val title: String,
        override val subtitle: String,
        val value: String,
        val keyboardType: KeyboardType = KeyboardType.Text,
        val onValueChange: (String) -> Unit,
    ) : SettingItem

    data class Info(
        override val key: String,
        override val title: String,
        override val subtitle: String,
    ) : SettingItem
}

// ---------- Row components ----------

@Composable
private fun SectionHeader(
    title: String,
    collapsible: Boolean = false,
    expanded: Boolean = false,
    onToggle: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 4.dp, start = 4.dp)
            .then(if (collapsible) Modifier.clickable(onClick = onToggle) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title.uppercase(),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.weight(1f),
        )
        if (collapsible) {
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ToggleRow(item: SettingItem.Toggle) {
    SettingRowBase(title = item.title, subtitle = item.subtitle) {
        Switch(
            checked = item.checked,
            onCheckedChange = item.onCheckedChange,
        )
    }
}

@Composable
private fun ChoiceRow(item: SettingItem.Choice) {
    SettingRowBase(title = item.title, subtitle = item.subtitle) {
        SingleChoiceSegmentedButtonRow {
            item.options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == item.selected,
                    onClick = { item.onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, item.options.size),
                ) {
                    Text(option)
                }
            }
        }
    }
}

@Composable
private fun SliderRow(item: SettingItem.Slider) {
    SettingRowBase(title = item.title, subtitle = item.subtitle) {
        Column(horizontalAlignment = Alignment.End) {
            Text("${item.value.toInt()}", fontWeight = FontWeight.Bold)
            Slider(
                value = item.value,
                onValueChange = item.onValueChange,
                onValueChangeFinished = item.onValueChangeFinished,
                valueRange = item.range,
                modifier = Modifier.width(160.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownRow(item: SettingItem.Dropdown) {
    var expanded by remember { mutableStateOf(false) }
    SettingRowBase(title = item.title, subtitle = item.subtitle) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = item.selected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .width(160.dp)
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable) //.menuAnchor(MenuAnchorType.PrimaryNotEditable) // .menuAnchor(), upgrade to compatible material3
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                item.options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            item.onSelect(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun TextInputRow(item: SettingItem.TextInput) {
    SettingRowBase(title = item.title, subtitle = item.subtitle) {
        OutlinedTextField(
            value = item.value,
            onValueChange = item.onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = item.keyboardType),
            modifier = Modifier.width(160.dp),
        )
    }
}

@Composable
private fun InfoRow(item: SettingItem.Info) {
    SettingRowBase(title = item.title, subtitle = item.subtitle) {
        Icon(
            Icons.Default.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingRowBase(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium)
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}
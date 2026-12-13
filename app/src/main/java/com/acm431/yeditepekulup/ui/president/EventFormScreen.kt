package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.seed.CampusLocations
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.PillChip
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

/**
 * Etkinlik oluştur / düzenle: Başlık, Açıklama, Tarih seçici, 24 saat Saat seçici, Kampüs konumu, Kontenjan.
 * Geçmiş tarih/saat ve onaylı katılımcı sayısının altındaki kontenjan engellenir.
 */
@Composable
fun EventFormScreen(
    viewModel: PresidentViewModel,
    eventId: String?,
    onBack: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val form by viewModel.form.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val completed by viewModel.formCompleted.collectAsStateWithLifecycle()

    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val eventsLoaded = events != null

    LaunchedEffect(eventId, eventsLoaded) {
        if (eventsLoaded) viewModel.startEventForm(eventId)
    }
    LaunchedEffect(completed) {
        if (completed) {
            viewModel.consumeFormCompleted()
            onBack()
        }
    }

    val isEditing = eventId != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        YuniHeroHeader(
            backLabel = s.clubEventsTitle,
            onBack = onBack,
            title = if (isEditing) s.eventFormEditTitle else s.eventFormCreateTitle
        )
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            YuniTextField(
                value = form.title,
                onValueChange = viewModel::onFormTitleChange,
                label = s.fieldTitle,
                placeholder = s.fieldTitlePlaceholder,
                capitalization = KeyboardCapitalization.Sentences,
                maxLength = 120,
                errorText = form.errors[EventFormField.TITLE]?.let { s.fieldError(it) }
            )
            YuniTextField(
                value = form.description,
                onValueChange = viewModel::onFormDescriptionChange,
                label = s.fieldDescription,
                placeholder = s.fieldDescriptionPlaceholder,
                capitalization = KeyboardCapitalization.Sentences,
                singleLine = false,
                minLines = 4,
                imeAction = ImeAction.Default,
                maxLength = 2000,
                errorText = form.errors[EventFormField.DESCRIPTION]?.let { s.fieldError(it) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PickerField(
                    label = s.fieldDate,
                    value = if (form.date.isBlank()) null else DateUtils.formatDateOnly(form.date, language),
                    placeholder = s.selectDate,
                    icon = Icons.Outlined.Event,
                    errorText = form.errors[EventFormField.DATE]?.let { s.fieldError(it) },
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                PickerField(
                    label = s.fieldTime,
                    value = form.time.ifBlank { null },
                    placeholder = s.selectTime,
                    icon = Icons.Outlined.Schedule,
                    errorText = form.errors[EventFormField.TIME]?.let { s.fieldError(it) },
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
            YuniTextField(
                value = form.location,
                onValueChange = viewModel::onFormLocationChange,
                label = s.fieldLocation,
                placeholder = s.fieldLocationPlaceholder,
                capitalization = KeyboardCapitalization.Words,
                maxLength = 120,
                errorText = form.errors[EventFormField.LOCATION]?.let { s.fieldError(it) }
            )
            Text(text = s.commonLocations, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CampusLocations.common) { location ->
                PillChip(
                    text = location,
                    selected = form.location == location,
                    onClick = { viewModel.onFormLocationChange(location) }
                )
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            YuniTextField(
                value = form.capacity,
                onValueChange = viewModel::onFormCapacityChange,
                label = s.fieldCapacity,
                placeholder = s.fieldCapacityPlaceholder,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                errorText = form.errors[EventFormField.CAPACITY]?.let { s.fieldError(it, form.approvedCount) },
                supportingText = if (isEditing) s.approvedSoFar(form.approvedCount) else null
            )
            PrimaryButton(
                text = if (isEditing) s.saveEvent else s.createEvent,
                onClick = viewModel::saveEvent,
                loading = form.saving,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDatePicker) {
        EventDatePickerDialog(
            initialDate = form.date,
            onDismiss = { showDatePicker = false },
            onConfirm = { isoDate ->
                viewModel.onFormDateChange(isoDate)
                showDatePicker = false
            }
        )
    }
    if (showTimePicker) {
        EventTimePickerDialog(
            initialTime = form.time,
            onDismiss = { showTimePicker = false },
            onConfirm = { time ->
                viewModel.onFormTimeChange(time)
                showTimePicker = false
            }
        )
    }
}

/** Tıklanınca seçici açan, metin alanı görünümlü kutu. */
@Composable
private fun PickerField(
    label: String,
    value: String?,
    placeholder: String,
    icon: ImageVector,
    errorText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(24.dp)
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(shape)
                .background(colors.inputBackground)
                .border(1.dp, if (errorText != null) colors.rejectedBackground else colors.inputBorder, shape)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = colors.linkText)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value ?: placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = if (value != null) colors.textPrimary else colors.placeholder,
                maxLines = 2
            )
        }
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = if (colors.isDark) colors.textPrimary else colors.rejectedBackground,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

/** Material3 DatePicker (deneysel API, @OptIn ile). Bugünden önceki günler seçilemez. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventDatePickerDialog(
    initialDate: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val todayUtc = remember { DateUtils.todayStartUtcMillis() }
    val currentYear = remember { DateUtils.currentYear() }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = DateUtils.utcMillisFromIsoDate(initialDate) ?: todayUtc,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayUtc
            override fun isSelectableYear(year: Int): Boolean = year >= currentYear
        }
    )
    val pickerColors = DatePickerDefaults.colors(
        containerColor = colors.dialogSurface,
        titleContentColor = colors.textSecondary,
        headlineContentColor = colors.textPrimary,
        weekdayContentColor = colors.textSecondary,
        navigationContentColor = colors.textPrimary,
        dayContentColor = colors.textPrimary,
        selectedDayContainerColor = colors.primary,
        selectedDayContentColor = colors.onPrimary,
        todayContentColor = colors.linkText,
        todayDateBorderColor = colors.linkText,
        selectedYearContainerColor = colors.primary,
        selectedYearContentColor = colors.onPrimary
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onConfirm(DateUtils.isoDateFromUtcMillis(it)) }
            }) {
                Text(text = s.select, color = colors.linkText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = s.cancel, color = colors.linkText)
            }
        },
        colors = pickerColors
    ) {
        DatePicker(state = state, colors = pickerColors)
    }
}

/** Material3 TimePicker, 24 saat biçiminde (deneysel API, @OptIn ile). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventTimePickerDialog(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val parsed = remember(initialTime) { DateUtils.parseTime(initialTime) }
    val state = rememberTimePickerState(
        initialHour = parsed?.hour ?: 18,
        initialMinute = parsed?.minute ?: 0,
        is24Hour = true
    )
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(colors.dialogSurface)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = s.selectTime,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(16.dp))
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = colors.surfaceVariant,
                    clockDialSelectedContentColor = colors.onPrimary,
                    clockDialUnselectedContentColor = colors.textPrimary,
                    selectorColor = colors.primary,
                    containerColor = colors.dialogSurface,
                    timeSelectorSelectedContainerColor = colors.primary,
                    timeSelectorUnselectedContainerColor = colors.surfaceVariant,
                    timeSelectorSelectedContentColor = colors.onPrimary,
                    timeSelectorUnselectedContentColor = colors.textPrimary
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = s.cancel, color = colors.linkText)
                }
                TextButton(onClick = { onConfirm(DateUtils.formatTime(state.hour, state.minute)) }) {
                    Text(text = s.select, color = colors.linkText)
                }
            }
        }
    }
}

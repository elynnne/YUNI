package com.acm431.yeditepekulup.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.SearchUtils

@Composable
private fun yuniTextFieldColors(): TextFieldColors {
    val colors = LocalAppColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        disabledTextColor = colors.textSecondary,
        errorTextColor = colors.textPrimary,
        focusedContainerColor = colors.inputBackground,
        unfocusedContainerColor = colors.inputBackground,
        disabledContainerColor = colors.inputBackground,
        errorContainerColor = colors.inputBackground,
        cursorColor = colors.inputFocusedBorder,
        focusedBorderColor = colors.inputFocusedBorder,
        unfocusedBorderColor = colors.inputBorder,
        disabledBorderColor = colors.inputBorder,
        errorBorderColor = colors.rejectedBackground,
        focusedPlaceholderColor = colors.placeholder,
        unfocusedPlaceholderColor = colors.placeholder,
        focusedTrailingIconColor = colors.textSecondary,
        unfocusedTrailingIconColor = colors.textSecondary,
        focusedLeadingIconColor = colors.textSecondary,
        unfocusedLeadingIconColor = colors.textSecondary
    )
}

/** Figma'daki gibi üstte etiket, altta 24dp yuvarlatılmış kenarlıklı metin alanı. */
@Composable
fun YuniTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    errorText: String? = null,
    supportingText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLength: Int? = null,
    enabled: Boolean = true,
    onImeAction: (() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val s = strings()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                if (maxLength == null || newValue.length <= maxLength) onValueChange(newValue)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(text = placeholder, style = MaterialTheme.typography.bodyLarge) }
            } else {
                null
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) s.hidePassword else s.showPassword
                        )
                    }
                }
            } else {
                null
            },
            isError = errorText != null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = if (onImeAction != null) KeyboardActions(onAny = { onImeAction() }) else KeyboardActions.Default,
            shape = RoundedCornerShape(24.dp),
            colors = yuniTextFieldColors()
        )
        FieldMessage(errorText = errorText, supportingText = supportingText)
    }
}

@Composable
private fun FieldMessage(errorText: String?, supportingText: String?) {
    val colors = LocalAppColors.current
    when {
        errorText != null -> Text(
            text = errorText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (colors.isDark) colors.textPrimary else colors.rejectedBackground,
            modifier = Modifier.padding(start = 6.dp, top = 4.dp)
        )
        supportingText != null -> Text(
            text = supportingText,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            modifier = Modifier.padding(start = 6.dp, top = 4.dp)
        )
    }
}

/** Kapsül arama çubuğu. */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val s = strings()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(text = placeholder, style = MaterialTheme.typography.bodyLarge, maxLines = 1) },
        leadingIcon = { Icon(imageVector = Icons.Outlined.Search, contentDescription = s.searchDescription) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = s.clear)
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape = RoundedCornerShape(28.dp),
        colors = yuniTextFieldColors()
    )
}

/** Seçim listesi öğesi: [key] Firestore'a yazılan değer, [label] ekranda gösterilen (dile göre) metin. */
data class SelectionOption(val key: String, val label: String, val supporting: String? = null)

/**
 * Tıklandığında aşağı doğru açılan, içinde hızlı arama bulunan ve dikey kaydırılabilen
 * (verticalScroll + heightIn(max = 280.dp)) seçim alanı. 71 bölüm ve 46 kulüp listesi için kullanılır.
 */
@Composable
fun SelectionField(
    label: String,
    placeholder: String,
    searchPlaceholder: String,
    options: List<SelectionOption>,
    selectedKey: String?,
    onSelect: (SelectionOption) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null
) {
    val colors = LocalAppColors.current
    val s = strings()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val selected = options.firstOrNull { it.key == selectedKey }
    val fieldShape = RoundedCornerShape(24.dp)
    val borderColor = when {
        errorText != null -> colors.rejectedBackground
        expanded -> colors.inputFocusedBorder
        else -> colors.inputBorder
    }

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
                .clip(fieldShape)
                .background(colors.inputBackground)
                .border(if (expanded) 2.dp else 1.dp, borderColor, fieldShape)
                .clickable(role = Role.DropdownList) { expanded = !expanded }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selected?.label ?: placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected != null) colors.textPrimary else colors.placeholder,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
        AnimatedVisibility(visible = expanded) {
            val filtered = remember(query, options) {
                options.filter { SearchUtils.matchesQuery(query, it.label, it.supporting, it.key) }
            }
            Column(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.cardBackground)
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                    .padding(8.dp)
            ) {
                SearchField(value = query, onValueChange = { query = it }, placeholder = searchPlaceholder)
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (filtered.isEmpty()) {
                        Text(
                            text = s.noResults,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    filtered.forEachIndexed { index, option ->
                        val isSelected = option.key == selectedKey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) colors.chipUnselectedBackground else colors.cardBackground)
                                .clickable(role = Role.Button) {
                                    onSelect(option)
                                    expanded = false
                                    query = ""
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = colors.textPrimary
                                )
                                if (option.supporting != null) {
                                    Text(
                                        text = option.supporting,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = colors.linkText)
                            }
                        }
                        if (index < filtered.lastIndex) {
                            HorizontalDivider(color = colors.divider.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
        FieldMessage(errorText = errorText, supportingText = null)
    }
}

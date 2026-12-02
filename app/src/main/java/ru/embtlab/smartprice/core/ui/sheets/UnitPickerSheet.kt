package ru.embtlab.smartprice.core.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.embtlab.smartprice.domain.model.product.ProductUnit
import ru.embtlab.smartprice.domain.model.product.UnitCategory
import ru.embtlab.smartprice.presentation.theme.icons.AppIcons
import ru.embtlab.smartprice.presentation.theme.icons.Close
import ru.embtlab.smartprice.presentation.theme.icons.Search

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UnitPickerSheet(
    selectedUnit: ProductUnit,
    onUnitSelected: (ProductUnit) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val isKeyboardOpen = WindowInsets.isImeVisible

    // Открывается наполовину (PartiallyExpanded), но разрешает полное раскрытие (Expanded)
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded
    )

    // Как только пользователь нажал в поиск и открылась клавиатура — плавно поднимаем шторку вверх
    LaunchedEffect(isKeyboardOpen) {
        if (isKeyboardOpen) {
            sheetState.expand()
        }
    }

    val filteredUnits = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            ProductUnit.entries
        } else {
            val query = searchQuery.trim().lowercase()
            ProductUnit.entries.filter { unit ->
                unit.label.lowercase().contains(query) ||
                        unit.fullName.lowercase().contains(query) ||
                        unit.searchTags.any { it.contains(query) }
            }
        }
    }

    val categoryOrder = listOf(
        UnitCategory.WEIGHT,
        UnitCategory.VOLUME,
        UnitCategory.LENGTH,
        UnitCategory.AREA,
        UnitCategory.PACKAGING
    )

    val groupedUnits = remember(filteredUnits) {
        val groups = filteredUnits.groupBy { it.category }
        categoryOrder.mapNotNull { category ->
            groups[category]?.let { units -> category to units }
        }
    }

    val coroutineScope = rememberCoroutineScope()


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {

        val sheetIsKeyboardOpen = WindowInsets.isImeVisible
        BackHandler(enabled = !sheetIsKeyboardOpen) {
            coroutineScope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                onDismiss()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "Единица измерения",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск: рулон, капсулы, чай, мл...") },
                leadingIcon = {
                    Icon(
                        imageVector = AppIcons.Default.Search,
                        contentDescription = "Поиск"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = AppIcons.Default.Close,
                                contentDescription = "Очистить"
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedUnits.forEach { (category, units) ->
                    item(key = category.name) {
                        Text(
                            text = category.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            units.forEach { unit ->
                                val isSelected = unit == selectedUnit
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        onUnitSelected(unit)
                                        onDismiss()
                                    },
                                    label = {
                                        Text(
                                            text = "${unit.label} (${unit.fullName})",
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    modifier = Modifier.focusProperties { canFocus = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
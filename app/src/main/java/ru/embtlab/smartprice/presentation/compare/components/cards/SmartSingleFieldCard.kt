package ru.embtlab.smartprice.presentation.compare.components.cards

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collectLatest
import ru.embtlab.smartprice.core.ui.components.UnitDropdownMenu
import ru.embtlab.smartprice.domain.model.product.CalculatedItem
import ru.embtlab.smartprice.domain.model.product.DiscountType
import ru.embtlab.smartprice.domain.model.product.ProductItem
import ru.embtlab.smartprice.core.util.InputFormatters
import ru.embtlab.smartprice.core.util.KeyboardHelper
import ru.embtlab.smartprice.presentation.compare.components.common.DiscountSelectorRow
import ru.embtlab.smartprice.presentation.compare.components.common.ProductCalculationFooter
import ru.embtlab.smartprice.presentation.compare.components.common.ProductCardListener
import ru.embtlab.smartprice.presentation.compare.components.common.ProductHeader

@Composable
fun SmartSingleFieldCard(
    item: ProductItem,
    calcResult: CalculatedItem?,
    canDelete: Boolean,
    listener: ProductCardListener,
    modifier: Modifier = Modifier,
    recentNames: List<String> = emptyList(),
    onDeleteRecentName: (String) -> Unit = {},
    isVoiceTarget: Boolean = false,
    isFilledExplicit: Boolean = false,
    showScanButton: Boolean = true,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val currentView = LocalView.current

    val fieldFocusRequester = remember { FocusRequester() }
    val discountFocusRequester = remember { FocusRequester() }
    val dummyFocusRequester = remember { FocusRequester() }

    val isDiscountOpen = item.discountType == DiscountType.PERCENT
    val isBest = calcResult?.isBestChoice == true

    // Разделяем семантику: secondary для активного фокуса ввода, primary для победителя "Выгодно"
    val borderColor = when {
        isVoiceTarget -> MaterialTheme.colorScheme.secondary
        isBest -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = when {
        isVoiceTarget -> 2.5.dp
        isBest -> 2.dp
        else -> 1.dp
    }
    val cardContainerColor = when {
        isVoiceTarget -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
        isBest -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.surface
    }

    val dismissKeyboardAndFocus = {
        dummyFocusRequester.requestFocus()
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        KeyboardHelper.forceClose(currentView)
        listener.onEditingFinished(item.id)
    }

    var isFieldFocused by remember { mutableStateOf(false) }

    val initialFormatted = remember(item.id) {
        if (item.priceInput.isNotEmpty() && item.quantityInput.isNotEmpty()) {
            "${item.priceInput} / ${item.quantityInput}"
        } else {
            item.priceInput
        }
    }
    val combinedState = rememberTextFieldState(initialText = initialFormatted)

    // UI -> ViewModel (при вводе с клавиатуры)
    LaunchedEffect(combinedState, item.id) {
        snapshotFlow { combinedState.text.toString() }.collectLatest { currentText ->
            val tokens = currentText.split(Regex("""[\s/]+""")).filter { it.isNotEmpty() }
            if (tokens.isEmpty()) {
                if (item.priceInput.isNotEmpty()) listener.onPriceChange(item.id, "")
                if (item.quantityInput.isNotEmpty()) listener.onQuantityChange(item.id, "")
            } else {
                val newPrice = tokens[0]
                if (newPrice != item.priceInput) {
                    listener.onPriceChange(item.id, newPrice)
                }
                val newQuantity = if (tokens.size > 1) tokens[1] else ""
                if (newQuantity != item.quantityInput) {
                    listener.onQuantityChange(item.id, newQuantity)
                }
            }
        }
    }

    // ViewModel -> UI (при OCR-сканере, голосе, очистке или восстановлении из истории)
    LaunchedEffect(item.priceInput, item.quantityInput, isFieldFocused) {
        if (!isFieldFocused) {
            val formatted = if (item.priceInput.isNotEmpty() && item.quantityInput.isNotEmpty()) {
                "${item.priceInput} / ${item.quantityInput}"
            } else if (item.priceInput.isNotEmpty()) {
                item.priceInput
            } else {
                ""
            }
            if (combinedState.text.toString() != formatted) {
                combinedState.setTextAndPlaceCursorAtEnd(formatted)
            }
        }
    }



    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { listener.onCardFocused(item.id) }
            .focusProperties {
                onExit = { FocusRequester.Cancel }
            },
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(borderWidth, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = cardContainerColor
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(0.dp)
                    .focusRequester(dummyFocusRequester)
                    .focusable()
            )

            ProductHeader(
                id = item.id,
                name = item.name,
                canDelete = canDelete,
                isFilled = isFilledExplicit,
                listener = listener,
                recentNames = recentNames,
                onDeleteRecentName = onDeleteRecentName,
                showScanButton = showScanButton,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (combinedState.text.isEmpty()) {
                        Text(
                            text = "Цена / Кол-во (напр. 150/0.9)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    BasicTextField(
                        state = combinedState,
                        inputTransformation = InputTransformation {
                            val raw = asCharSequence().toString()
                            val filtered = raw.filter {
                                it.isDigit() || it == '.' || it == ',' || it == ' ' || it == '/'
                            }
                            val tokens =
                                filtered.split(Regex("""[\s/]+""")).filter { it.isNotEmpty() }
                            val sanitized = when {
                                tokens.isEmpty() -> filtered
                                tokens.size == 1 -> {
                                    val cleanPrice =
                                        InputFormatters.sanitizePrice(tokens[0], item.priceInput)
                                    val trailingSeparator =
                                        filtered.dropWhile { it != ' ' && it != '/' }
                                    cleanPrice + trailingSeparator
                                }

                                else -> {
                                    val cleanPrice =
                                        InputFormatters.sanitizePrice(tokens[0], item.priceInput)
                                    val cleanQuantity = InputFormatters.sanitizeQuantity(
                                        tokens[1],
                                        item.quantityInput
                                    )
                                    val separator = filtered
                                        .dropWhile { it.isDigit() || it == '.' || it == ',' }
                                        .takeWhile { it == ' ' || it == '/' }
                                        .ifEmpty { " / " }
                                    "$cleanPrice$separator$cleanQuantity"
                                }
                            }
                            if (sanitized != raw) {
                                replace(0, length, sanitized)
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = if (isDiscountOpen) ImeAction.Next else ImeAction.Done
                        ),
                        onKeyboardAction = {
                            if (isDiscountOpen) {
                                discountFocusRequester.requestFocus()
                            } else {
                                dismissKeyboardAndFocus()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(fieldFocusRequester)
                            .focusProperties {
                                if (!isDiscountOpen) {
                                    next = dummyFocusRequester
                                    down = dummyFocusRequester
                                }
                                onExit = { FocusRequester.Cancel }
                            }
                            .onFocusChanged { focusState ->
                                isFieldFocused = focusState.isFocused
                                if (focusState.isFocused) {
                                    listener.onCardFocused(item.id)
                                }
                            }
                            .onKeyEvent { keyEvent ->
                                if (keyEvent.type == KeyEventType.KeyUp &&
                                    (keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter ||
                                            keyEvent.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER)
                                ) {
                                    if (!isDiscountOpen) {
                                        dismissKeyboardAndFocus()
                                        return@onKeyEvent true
                                    }
                                }
                                false
                            }
                    )
                }

                UnitDropdownMenu(
                    selectedUnit = item.unit,
                    onUnitSelect = { listener.onUnitChange(item.id, it) },
                    onMenuOpened = { listener.onCardFocused(item.id) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            DiscountSelectorRow(
                item = item,
                listener = listener,
                discountFocusRequester = discountFocusRequester,
                dummyFocusRequester = dummyFocusRequester,
                onFocused = {
                    listener.onCardFocused(item.id)
                },
                onDoneAction = {
                    dismissKeyboardAndFocus()
                }
            )

            ProductCalculationFooter(unit = item.unit, calcResult = calcResult)
        }
    }
}
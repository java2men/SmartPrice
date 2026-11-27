package ru.embtlab.smartprice.domain.usecase.ocr

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import ru.embtlab.smartprice.domain.model.ocr.OcrTextLine
import ru.embtlab.smartprice.domain.model.product.ProductUnit

class ParsePriceTagUseCaseTest {

    private lateinit var useCase: ParsePriceTagUseCase

    @Before
    fun setUp() {
        useCase = ParsePriceTagUseCase()
    }

    @Test
    fun `extracts central large price and weight while ignoring article codes and discounts`() {
        val lines = listOf(
            // Мелкий артикул в углу (должен быть отброшен)
            OcrTextLine(text = "Код: 482910", left = 10f, top = 10f, right = 150f, bottom = 30f),
            // Бейдж скидки (должен быть отброшен)
            OcrTextLine(text = "-25%", left = 800f, top = 20f, right = 950f, bottom = 70f),
            // Главная цена в центре кадра с крупным шрифтом
            OcrTextLine(text = "149.90", left = 350f, top = 180f, right = 650f, bottom = 320f),
            // Вес упаковки
            OcrTextLine(text = "Масса нетто 450 г", left = 100f, top = 400f, right = 450f, bottom = 440f)
        )
        val fullText = lines.joinToString("\n") { it.text }

        val result = useCase.parseFromLines(
            lines = lines,
            fullText = fullText,
            frameWidth = 1000,
            frameHeight = 500
        )

        assertEquals("149.90", result.price)
        assertEquals("450", result.quantity)
        assertEquals(ProductUnit.GRAM, result.unit)
    }

    @Test
    fun `normalizes common OCR Latin typos like r or g after digits into grams`() {
        val lines = listOf(
            OcrTextLine(text = "89", left = 400f, top = 180f, right = 600f, bottom = 300f),
            OcrTextLine(text = "Печенье 900r", left = 100f, top = 380f, right = 400f, bottom = 420f)
        )
        val fullText = lines.joinToString("\n") { it.text }

        val result = useCase.parseFromLines(
            lines = lines,
            fullText = fullText,
            frameWidth = 1000,
            frameHeight = 500
        )

        assertEquals("89", result.price)
        assertEquals("900", result.quantity)
        assertEquals(ProductUnit.GRAM, result.unit)
    }

    @Test
    fun `extracts volume in liters and price with special dot separator`() {
        val lines = listOf(
            OcrTextLine(text = "124•50", left = 380f, top = 170f, right = 620f, bottom = 310f),
            OcrTextLine(text = "Сок яблочный 1,5 л", left = 120f, top = 390f, right = 500f, bottom = 430f)
        )
        val fullText = lines.joinToString("\n") { it.text }

        val result = useCase.parseFromLines(
            lines = lines,
            fullText = fullText,
            frameWidth = 1000,
            frameHeight = 500
        )

        assertEquals("124.50", result.price)
        assertEquals("1.5", result.quantity)
        assertEquals(ProductUnit.LITER, result.unit)
    }
}

package ru.embtlab.smartprice.domain.usecase.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import ru.embtlab.smartprice.domain.model.product.DiscountType
import ru.embtlab.smartprice.domain.model.product.ProductUnit

class ParseVoiceInputUseCaseTest {

    private lateinit var useCase: ParseVoiceInputUseCase

    @Before
    fun setUp() {
        useCase = ParseVoiceInputUseCase()
    }

    @Test
    fun `parses standard phrase with name quantity unit and price`() {
        val result = useCase("молоко 1 литр 89 рублей")

        assertEquals("Молоко", result.name)
        assertEquals("89", result.price)
        assertEquals("1", result.quantity)
        assertEquals(ProductUnit.LITER, result.unit)
        assertNull(result.discountType)
    }

    @Test
    fun `parses spoken Russian number words and kopecks`() {
        val result = useCase("сыр двести пятьдесят грамм сто сорок рублей пятьдесят копеек")

        assertEquals("Сыр", result.name)
        assertEquals("140.50", result.price)
        assertEquals("250", result.quantity)
        assertEquals(ProductUnit.GRAM, result.unit)
    }

    @Test
    fun `parses colloquial measurements like полкило and полтора`() {
        val halfKg = useCase("творог полкило 180 руб")
        assertEquals("Творог", halfKg.name)
        assertEquals("500", halfKg.quantity)
        assertEquals(ProductUnit.GRAM, halfKg.unit)
        assertEquals("180", halfKg.price)

        val oneAndHalfLiter = useCase("сок полтора литра 135 рублей")
        assertEquals("Сок", oneAndHalfLiter.name)
        assertEquals("1.5", oneAndHalfLiter.quantity)
        assertEquals(ProductUnit.LITER, oneAndHalfLiter.unit)
        assertEquals("135", oneAndHalfLiter.price)
    }

    @Test
    fun `parses bundle promotions and percent discounts`() {
        val onePlusOne = useCase("йогурт 120 грамм 60 рублей акция 1+1")
        assertEquals("Йогурт", onePlusOne.name)
        assertEquals("60", onePlusOne.price)
        assertEquals("120", onePlusOne.quantity)
        assertEquals(DiscountType.ONE_PLUS_ONE, onePlusOne.discountType)

        val percentDiscount = useCase("кофе 250 г 450 рублей скидка 20 процентов")
        assertEquals("Кофе", percentDiscount.name)
        assertEquals("450", percentDiscount.price)
        assertEquals("250", percentDiscount.quantity)
        assertEquals(DiscountType.PERCENT, percentDiscount.discountType)
        assertEquals("20", percentDiscount.discountPercent)
    }

    @Test
    fun `parses numbers without explicit ruble word`() {
        val result = useCase("масло сливочное 180 грамм 165")

        assertEquals("Масло сливочное", result.name)
        assertEquals("165", result.price)
        assertEquals("180", result.quantity)
        assertEquals(ProductUnit.GRAM, result.unit)
    }

    @Test
    fun `blank input returns empty parsed result`() {
        val result = useCase("   ")

        assertNull(result.name)
        assertNull(result.price)
        assertNull(result.quantity)
        assertNull(result.unit)
        assertNull(result.discountType)
    }
}

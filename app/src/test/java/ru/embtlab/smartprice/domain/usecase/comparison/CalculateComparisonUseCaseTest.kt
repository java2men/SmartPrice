package ru.embtlab.smartprice.domain.usecase.comparison

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import ru.embtlab.smartprice.domain.model.product.DiscountType
import ru.embtlab.smartprice.domain.model.product.ProductItem
import ru.embtlab.smartprice.domain.model.product.ProductUnit

class CalculateComparisonUseCaseTest {

    private lateinit var useCase: CalculateComparisonUseCase

    @Before
    fun setUp() {
        useCase = CalculateComparisonUseCase()
    }

    @Test
    fun `empty or incomplete items return empty results without conflict`() {
        val items = listOf(
            ProductItem(id = "1", priceInput = "", quantityInput = ""),
            ProductItem(id = "2", priceInput = "100", quantityInput = "0")
        )

        val (results, hasConflict) = useCase(items)

        assertTrue(results.isEmpty())
        assertFalse(hasConflict)
    }

    @Test
    fun `single valid item calculates unit price without best choice badge`() {
        val items = listOf(
            ProductItem(id = "1", priceInput = "90", quantityInput = "900", unit = ProductUnit.GRAM),
            ProductItem(id = "2", priceInput = "", quantityInput = "")
        )

        val (results, hasConflict) = useCase(items)

        assertEquals(1, results.size)
        assertFalse(hasConflict)
        assertEquals(100.0, results[0].unitPrice, 0.01)
        assertFalse(results[0].isBestChoice)
        assertEquals(0.0, results[0].percentMoreExpensive, 0.01)
    }

    @Test
    fun `compares different units of same category and marks best choice`() {
        val items = listOf(
            ProductItem(id = "1", priceInput = "90", quantityInput = "900", unit = ProductUnit.GRAM),     // 100 ₽/кг
            ProductItem(id = "2", priceInput = "120", quantityInput = "1", unit = ProductUnit.KILOGRAM)  // 120 ₽/кг (+20%)
        )

        val (results, hasConflict) = useCase(items)

        assertFalse(hasConflict)
        assertEquals(2, results.size)

        val first = results.first { it.product.id == "1" }
        val second = results.first { it.product.id == "2" }

        assertTrue(first.isBestChoice)
        assertEquals(100.0, first.unitPrice, 0.01)
        assertEquals(0.0, first.percentMoreExpensive, 0.01)

        assertFalse(second.isBestChoice)
        assertEquals(120.0, second.unitPrice, 0.01)
        assertEquals(20.0, second.percentMoreExpensive, 0.01)
    }

    @Test
    fun `applies percent and bundle discounts correctly`() {
        val items = listOf(
            // 200 ₽ за 1 л со скидкой 50% -> 100 ₽/л
            ProductItem(
                id = "1",
                priceInput = "200",
                quantityInput = "1",
                unit = ProductUnit.LITER,
                discountType = DiscountType.PERCENT,
                customDiscountPercentInput = "50"
            ),
            // 180 ₽ за 1 л по акции 1+1 (эффективная скидка 50%) -> 90 ₽/л (победитель)
            ProductItem(
                id = "2",
                priceInput = "180",
                quantityInput = "1000",
                unit = ProductUnit.MILLILITER,
                discountType = DiscountType.ONE_PLUS_ONE
            ),
            // 150 ₽ за 1 л по акции 2+1 (скидка 33.33%) -> 100 ₽/л
            ProductItem(
                id = "3",
                priceInput = "150",
                quantityInput = "1",
                unit = ProductUnit.LITER,
                discountType = DiscountType.TWO_PLUS_ONE
            )
        )

        val (results, hasConflict) = useCase(items)

        assertFalse(hasConflict)
        val item1 = results.first { it.product.id == "1" }
        val item2 = results.first { it.product.id == "2" }
        val item3 = results.first { it.product.id == "3" }

        assertEquals(100.0, item1.unitPrice, 0.01)
        assertEquals(90.0, item2.unitPrice, 0.01)
        assertEquals(100.0, item3.unitPrice, 0.01)

        assertTrue(item2.isBestChoice)
        assertFalse(item1.isBestChoice)
        assertFalse(item3.isBestChoice)
    }

    @Test
    fun `incompatible categories return conflict flag and disable best choice`() {
        val items = listOf(
            ProductItem(id = "1", priceInput = "100", quantityInput = "500", unit = ProductUnit.GRAM),
            ProductItem(id = "2", priceInput = "100", quantityInput = "500", unit = ProductUnit.MILLILITER)
        )

        val (results, hasConflict) = useCase(items)

        assertTrue(hasConflict)
        assertEquals(2, results.size)
        assertTrue(results.none { it.isBestChoice })
    }
}

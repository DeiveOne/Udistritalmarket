package com.udistrital.market

import com.udistrital.market.model.DealType
import com.udistrital.market.viewmodel.PublishViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PublishViewModelTest {

    @Test
    fun needsPriceIsTrueForSaleAndLoan() {
        val vm = PublishViewModel()
        vm.onDealTypeChange(DealType.SALE)
        assertTrue(vm.needsPrice)

        vm.onDealTypeChange(DealType.LOAN)
        assertTrue(vm.needsPrice)
    }

    @Test
    fun needsPriceIsFalseForExchange() {
        val vm = PublishViewModel()
        vm.onDealTypeChange(DealType.EXCHANGE)
        assertFalse(vm.needsPrice)
    }

    @Test
    fun priceFilteringOnlyKeepsDigits() {
        val vm = PublishViewModel()
        vm.onPriceChange("12a34$5")
        assertEquals("12345", vm.price)
    }
}
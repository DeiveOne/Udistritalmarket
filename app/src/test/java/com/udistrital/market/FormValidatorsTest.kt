package com.udistrital.market

import com.udistrital.market.viewmodel.FormValidators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormValidatorsTest {

    @Test
    fun emailWithoutDomainIsValid() {
        assertNull(FormValidators.email("juan.perez"))
    }

    @Test
    fun emailWithInstitutionalDomainIsValid() {
        assertNull(FormValidators.email("juan@udistrital.edu.co"))
    }

    @Test
    fun emailWithOtherDomainIsRejected() {
        assertEquals(R.string.error_email_domain, FormValidators.email("juan@gmail.com"))
    }

    @Test
    fun emptyEmailIsRequired() {
        assertEquals(R.string.error_required, FormValidators.email(""))
    }

    @Test
    fun shortPasswordIsRejected() {
        assertEquals(R.string.error_password_short, FormValidators.password("123"))
    }

    @Test
    fun titleMustHaveValidLength() {
        assertEquals(R.string.error_title_length, FormValidators.title("abc"))
        assertNull(FormValidators.title("Libro de cálculo"))
    }

    @Test
    fun priceMustBePositive() {
        assertEquals(R.string.error_price_invalid, FormValidators.price("0"))
        assertNull(FormValidators.price("15000"))
    }
}
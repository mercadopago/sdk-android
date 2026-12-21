package com.mercadopago.sdk.android.googlepay.domain.model

import com.mercadopago.sdk.android.domain.model.CountryCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class GooglePaySiteTest {
    @Test
    fun `when any SDK country is used Then it has a Google Pay site`() {
        CountryCode.entries.forEach { country ->
            assertEquals(2, GooglePaySite.fromCountry(country).countryCode.length)
        }
    }

    @Test
    fun `when the country has a fixed currency Then the site carries it`() {
        assertEquals(GooglePaySite("BR", "BRL", "MLB"), GooglePaySite.fromCountry(CountryCode.BRA))
        assertEquals(GooglePaySite("AR", "ARS", "MLA"), GooglePaySite.fromCountry(CountryCode.ARG))
        assertEquals(GooglePaySite("MX", "MXN", "MLM"), GooglePaySite.fromCountry(CountryCode.MEX))
    }

    @Test
    fun `when the country has no fixed currency Then the site currency is null`() {
        assertNull(GooglePaySite.fromCountry(CountryCode.CRI).currencyCode)
    }
}

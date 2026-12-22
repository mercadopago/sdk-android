package com.mercadopago.sdk.android.googlepay.domain.model

import com.mercadopago.sdk.android.domain.model.CountryCode

internal data class GooglePaySite(
    val countryCode: String,
    val currencyCode: String?,
    val siteId: String,
) {
    companion object {
        private val SITES = mapOf(
            CountryCode.ARG to GooglePaySite("AR", "ARS", "MLA"),
            CountryCode.BRA to GooglePaySite("BR", "BRL", "MLB"),
            CountryCode.MEX to GooglePaySite("MX", "MXN", "MLM"),
            CountryCode.COL to GooglePaySite("CO", "COP", "MCO"),
            CountryCode.CHL to GooglePaySite("CL", "CLP", "MLC"),
            CountryCode.URY to GooglePaySite("UY", "UYU", "MLU"),
            CountryCode.PER to GooglePaySite("PE", "PEN", "MPE"),
            CountryCode.CRI to GooglePaySite("CR", null, "MCR"),
            CountryCode.ECU to GooglePaySite("EC", null, "MEC"),
            CountryCode.DOM to GooglePaySite("DO", null, "MRD"),
            CountryCode.VEN to GooglePaySite("VE", null, "MLV"),
            CountryCode.PAN to GooglePaySite("PA", null, "MPA"),
            CountryCode.BOL to GooglePaySite("BO", null, "MBO"),
            CountryCode.PRY to GooglePaySite("PY", null, "MPY"),
            CountryCode.GTM to GooglePaySite("GT", null, "MGT"),
            CountryCode.HND to GooglePaySite("HN", null, "MHN"),
            CountryCode.SLV to GooglePaySite("SV", null, "MSV"),
            CountryCode.NIC to GooglePaySite("NI", null, "MNI"),
            CountryCode.CUB to GooglePaySite("CU", null, "MCU"),
        )

        fun fromCountry(
            country: CountryCode,
        ): GooglePaySite = SITES.getValue(country)
    }
}

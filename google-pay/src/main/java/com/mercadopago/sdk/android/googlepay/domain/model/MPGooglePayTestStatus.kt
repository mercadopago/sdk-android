package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Result simulated by the payment when the environment is [MPGooglePayEnvironment.Sandbox].
 *
 * The codes come from the
 * [test cards documentation](https://www.mercadopago.com.br/developers/pt/docs/your-integrations/test/cards) and are
 * sent in the `X-Test-Status` header of the tokenize.
 *
 * @property code value sent in the `X-Test-Status` header.
 */
enum class MPGooglePayTestStatus(
    val code: String,
) {
    /** Approved payment. */
    APPROVED("APRO"),

    /** Rejected with a general error. */
    REJECTED("OTHE"),

    /** Payment pending. */
    PENDING("CONT"),

    /** Rejected, with validation to authorize. */
    CALL_FOR_AUTHORIZATION("CALL"),

    /** Rejected for insufficient amount. */
    INSUFFICIENT_AMOUNT("FUND"),

    /** Rejected for invalid security code. */
    INVALID_SECURITY_CODE("SECU"),

    /** Rejected for a problem with the expiration date. */
    INVALID_EXPIRATION_DATE("EXPI"),

    /** Rejected for an error in the form. */
    INVALID_FORM("FORM"),

    /** Rejected for a missing card number. */
    MISSING_CARD_NUMBER("CARD"),

    /** Rejected for invalid installments. */
    INVALID_INSTALLMENTS("INST"),

    /** Rejected for a duplicated payment. */
    DUPLICATED_PAYMENT("DUPL"),

    /** Rejected for a disabled card. */
    DISABLED_CARD("LOCK"),

    /** Rejected for a card type that is not allowed. */
    CARD_TYPE_NOT_ALLOWED("CTNA"),

    /** Rejected for too many pin attempts. */
    PIN_ATTEMPTS_EXCEEDED("ATTE"),

    /** Rejected for being in the black list. */
    BLACK_LISTED("BLAC"),

    /** Not supported. */
    NOT_SUPPORTED("UNSU"),

    /** Used to apply a value rule in tests. */
    VALUE_RULE("TEST"),
}

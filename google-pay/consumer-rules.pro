# Gson reads @SerializedName at runtime; R8 strips annotations unless kept.
# Signature keeps generic types (e.g. Response<List<...>>), otherwise Gson returns LinkedTreeMap and the cast to
# the response DTO fails (ClassCastException) in the integrator's release build.
-keepattributes *Annotation*, Signature

# Public API only (explicit names): the domain models delivered to the integrator.
# Internal classes of these packages stay free to be obfuscated.
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult$* { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayError { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorType { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType$* { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment$* { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.MercadoPagoGooglePay { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.MercadoPagoGooglePay$Builder { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.MercadoPagoGooglePayKt { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButtonKt { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButtonOptions { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButtonTheme { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButtonType { public *; }
-keep public class com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayUnavailableBehavior { public *; }

# Request/response DTOs (ours and Google Pay's) and Retrofit services are only reached via reflection (Gson/Retrofit),
# so R8 full mode would otherwise rename, merge or strip them in the integrator's release build.
-keep class com.mercadopago.sdk.android.googlepay.data.remote.request.** { *; }
-keep class com.mercadopago.sdk.android.googlepay.data.remote.response.** { *; }
-keep interface com.mercadopago.sdk.android.googlepay.data.remote.service.** { *; }
-keep class com.mercadopago.sdk.android.googlepay.data.datasource.google.request.** { *; }
-keep class com.mercadopago.sdk.android.googlepay.data.datasource.google.response.** { *; }

# Melidata event data is serialized by Gson (@SerializedName); without the keep R8 strips the fields and the tracks
# reach Melidata without their properties in the integrator's release build.
-keep class com.mercadopago.sdk.android.googlepay.analytics.** { *; }

# Device SDK fingerprint is serialized by Gson in GooglePayTokenizeRequest ("device.fingerprint").
# Fingerprint nests other domain types, so keep the whole domain package.
-keep class com.mercadolibre.android.device.sdk.domain.** { *; }

# Changelog

All notable changes to the Mercado Pago SDK Android will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
## Unreleased

### Added
- `core-methods` depends on the KMP sdk-core (`com.mercadopago.sdk:core-android` and `featureflags-android`), both from the version catalog. `MercadoPagoCore` is provided internally through Koin (`MercadoPagoCoreProvider`) and recreated when the public key changes. No flow uses it yet and the public API does not change. For local development before the sdk-core is published, `MP_CORE_FROM_MAVEN_LOCAL=true` resolves only the `com.mercadopago.sdk` group from `mavenLocal`
- `core-methods` feature flags provider (internal) over the sdk-core `:featureflags`: catalog `SdkFeatureFlag` with `sdk_core_methods` (default `false`), prefetch of the catalog when `CoreMethods` is created, session value on read, default value on any failure, and a new client when the public key changes. No public API change
- `example` app trusts user certificates in debug builds only, so a debugging proxy can rewrite the `sdk_core_methods` flag response and force the core or legacy path of the core methods. No change in the SDK modules
- `core-methods` creates card tokens through the KMP sdk-core when the `sdk_core_methods` flag is on, for a new card and for a saved card with the security code and without the expiration date; a saved card with the expiration date or without the security code keeps the legacy path. The device JSON goes to the core as in the legacy body, the security code length is the one the SDK uses today, an empty security code goes as `null`, and the token keeps `token`, `lastFourDigits` and `cardId`. `GenerateCardTokenParams.toString()` no longer shows the card data. No public API change
- `core-methods` reads `installments` through the KMP sdk-core when the `sdk_core_methods` flag is on, in any processing mode: the core has no processing mode and returns the `aggregator` installments. Mapper of `Installment` and `PayerCost` (`Double` to `Float`, `payerCosts` to `payerCost`, `installments` to `instalments`; `formattedLabel` and the installment `thumbnail` are not exposed) and the choice in `CoreMethodsRepositoryImpl`. With the flag on, the core rules apply (BIN of 6 to 8 digits, amount from 0.01 to 1e13). No public API change
- `core-methods` reads `card_issuers` through the KMP sdk-core when the `sdk_core_methods` flag is on: mapper of `CardIssuer` (the core `name` is not exposed) and the choice in `CoreMethodsRepositoryImpl`. With the flag on, the core rules apply (BIN of 6 to 8 digits, payment method id not blank). No public API change
- `core-methods` reads `payment_methods` through the KMP sdk-core when the `sdk_core_methods` flag is on: mapper of `PaymentMethod` with the fields the SDKs read (`issuer.id`, `additionalInfoNeeded`, card rules), and the choice in `CoreMethodsRepositoryImpl`. With the flag on, the core rules apply (BIN of 6 to 8 digits). No public API change
- `core-methods` reads `identification_types` through the KMP sdk-core when the `sdk_core_methods` flag is on: core data source (internal), mappers of `IdentificationType` and of the core errors to `ResultError`, and the choice in `CoreMethodsRepositoryImpl`. API errors keep the legacy code and message. Transport errors keep the legacy codes, except that a refused connection comes as `NO_INTERNET` instead of `CONNECTION`, because the core does not separate it from a host that cannot be resolved; their messages are fixed texts (`timeout`, `no internet`, `network error`) instead of the exception message. A body the core cannot read is the new `INVALID_RESPONSE`. With the flag off the legacy path answers; without a core instance it returns `UNKNOWN_ERROR`. No public API change
- `core-methods` consumer rules add `-dontwarn org.slf4j.impl.StaticLoggerBinder`: Ktor, used by the sdk-core, depends on `slf4j-api`, and without the rule R8 fails integrator release builds with minify

### Changed
- `core-methods` and `checkout` bumped to `1.0.3` — consumer R8 rules fix (see Fixed below); `components` bumped to `1.0.3` (depends on `core-methods`) to keep published dependency versions consistent; `mp-extended` `1.0.3` and `sdk-android-bom` `1.0.3` are still unpublished and will ship pointing at these versions

### Fixed
- CircleCI `publish-maven` job now runs on `xlarge` with `GRADLE_OPTS` `-Xmx4g` (same as `build-artifacts`) — the default resource class ran out of memory and killed the Gradle daemon while publishing `core-methods`
- `core-methods` and `checkout` consumer ProGuard/R8 rules now keep annotation/`Signature` attributes, request/response DTOs, Retrofit services and Gson-mapped analytics/domain models; `core-methods` also keeps `ResultError` (parsed by Gson by field name — without it, BIN lookup errors such as a 404 from `payment_methods`/`installments` crashed integrator release builds with a `NullPointerException` in the error analytics) and the Device SDK `domain` package, so the `device` sent in `card_tokens` keeps its field names even without `mp-extended`
- `mp-extended` bumped to `1.0.3` and `sdk-android-bom` bumped to `1.0.3` — device session request now sends the public key in the `X-Public-Key` header via an OkHttp interceptor (as `checkout` does) instead of an empty `@Headers` value; consumer ProGuard/R8 rules now keep annotation/`Signature` attributes, the `mp-extended` request/response DTOs and Retrofit service, and the Device SDK `domain` package (`Fingerprint` and nested types), fixing the fingerprint payload and a `ClassCastException` on the device session response in integrator release builds with minify
- CircleCI's `verify-version-consistency` job branch filter now also matches `chore/release-*` (in addition to `main` and `release/*`) — this repo's release branches are named `chore/release-X.Y.Z`, so the check never actually ran before a release PR was merged into `main`, only after

### Changed
- `core`, `core-methods`, `mp-extended`, and `checkout` bumped to `1.0.1` — network-crash fix (`safeApiCall`); `analytics` and `sdk-android` bumped to `1.0.1` (depend on `core`), `components` bumped to `1.0.1` (depends on `core-methods`) to keep published dependency versions consistent; `sdk-android-bom` bumped to `1.0.1` to republish pointing at the new module versions
- All modules bumped to `1.0.0`: `core`, `analytics`, `sdk-android`, `core-methods`, `mp-extended`, `checkout`, `components`, `foundation`, `sdk-android-bom`
- BOM (`sdk-android-bom`) now includes `checkout`, `components`, and `foundation` in its dependency constraints — consumers no longer need to specify versions for these modules when using the BOM
### Removed
- Paparazzi snapshot images removed from git tracking — LFS objects were missing on the server (404); directory added to `.gitignore`

### Added
- CI `lint` job runs `.circleci/scripts/check-consumer-rules.sh`: fails when a module has Gson DTOs (`@SerializedName`) or Retrofit services without a package-wide keep and `-keepattributes *Annotation*, Signature` in its `consumer-rules.pro` (the file R8 applies in integrator release builds); existing gaps are tracked in `.circleci/consumer-rules-baseline.txt`
- `example` app now depends on `mp-extended`, so its consumer rules go through R8 in the minified `example` release build that CI already runs (`assembleRelease`)
- `MPCheckoutType.CardTransaction` — initiates a card payment against an existing order via `MPOrder(orderId, clientToken, amount, payer)`
- `MPPaymentData.CardTransaction` — success result carrying `orderId`, `orderStatus`, and `paymentMethodId`
- `MPUserCancelledContext.CardTransaction` — cancellation context with `fields` (list of `MPCancelledFieldState`) and `screens` visited
- `Screen` enum values `CARD_FORM` and `INSTALLMENTS` — identify which screens the user visited before cancelling
- `koverVerify` step added to CI pipeline to enforce 80% overall coverage threshold
- `AndroidManifest.xml` added to `core-methods` test source set — enables Robolectric-based unit tests that require an `Activity` context

### Changed
- CI coverage tasks updated from `koverHtmlReportDebug`/`koverXmlReportDebug` to `koverHtmlReport`/`koverXmlReport` (variant-agnostic tasks)
- `components` and `foundation` modules excluded from Kover coverage (`kover { disable() }`) — UI-only modules with no business logic to measure

### Fixed
- ProGuard rule added for `checkout`'s `ResponseError` — prevents member stripping in release builds
- ProGuard rules added for `core-methods`' `ResultError.Request` and `ResultError.Validation` — prevents member stripping in release builds
- Host app no longer crashes on a network call with no connectivity — `CoreMethodsRemoteDataSourceImpl`, `MPExtendedRemoteDataSourceImpl`, and checkout's `CardForm`/`Order`/`PaymentBrickInitialization` datasources now go through `:core`'s new `safeApiCall` wrapper, which converts a transport-level `IOException` (DNS failure, timeout, no connectivity) into a synthetic error `Response` instead of letting it escape uncaught; `TransportFailureBody`'s fields use `@SerializedName` so the JSON keys survive R8 minification

### Changed
- `PaymentMethod.Card` fields renamed from `allowedTypes`/`allowedBrands` to `excludedPaymentTypes`/`excludedPaymentMethods` — filter semantics changed from allowlist to excludelist;
- `PaymentMethod.Card` renamed to `MPPaymentMethodConfig.Card`
- defaults changed from full lists to empty lists (breaking change for callers using named parameters)

## [1.0.4] - 2026-11-27

### Added
- `components`: `MPPadlockCloseIcon` — padlock artwork matching the iOS Padlock-Close asset, used on the review & confirm and installments footers instead of the Material Lock icon

### Fixed
- `checkout`: UX findings for the checkout screens (CHOBK-5344) — Payment Brick and Method Selection now use `MPFixedFooter` like the other screens; `MPFixedFooter` shows totals below one unit (e.g. `$ 0,50`) and the formatted total defaults the decimal part to `00` when the BFF omits it; card form fields keep their focus styling after the initialization response arrives; `MPHeader` collapses into an inline bar on scroll; review & confirm typography aligned with iOS; CVV tooltip sized to the screen and anchored to its icon
- `checkout`: the CVV screen is protected with `FLAG_SECURE` while visible, so card data does not show up in screenshots or the recent-apps preview
- `checkout`: the `cvv_back` event is emitted without error data, matching the Melidata catalog (CHOBK-5479)
- `checkout`: `android:allowBackup="true"` removed from the library manifest, so it no longer merges into the integrator app's manifest
- `core-methods`: the `Meli-Session-id` header sent on tokenization now uses the Melidata session (`MPAnalytics`) instead of the per-`initialize()` SDK id, falling back to the SDK id when analytics is unavailable — the backend can now correlate tokenization with analytics events
- `core-methods`: identification types are compared case-insensitively (the BFF sends e.g. `Number`), so the numeric keyboard and digit filter apply correctly; unknown types stay as text
- `analytics`: session rotation and uid creation now run inside a single `DataStore.edit`, so concurrent readers get the same session and uid, and a corrupted session is replaced and persisted
- `sdk-android`: `mockwebserver` (a test library) removed from the module's published dependencies

### Changed
- `analytics`, `sdk-android`, `core-methods`, `components`, and `checkout` bumped to `1.0.4` for the fixes above; `mp-extended` bumped to `1.0.4` (depends on `analytics`, `sdk-android`, and `core-methods`) and `sdk-android-bom` bumped to `1.0.4` to republish pointing at the new module versions; `core` (`1.0.1`) and `foundation` (`1.0.0`) are unchanged

## [1.0.2] - 2026-10-06

### Added
- Privacy-safe native error observability for CoreMethods and Checkout while preserving existing public SDK behavior and legacy Melidata reporting

### Changed
- `analytics`, `sdk-android`, `core-methods`, `checkout`, `components`, `mp-extended`, and `sdk-android-bom` bumped to `1.0.2` for the observability release

## [0.2.2] - 2026-05-21
### Added
- `core-methods` error tracks now carry domain-specific context through dedicated event-data classes: `CardIssuersErrorData`, `IdentificationTypesErrorData`, `InstallmentsErrorData`, `PaymentMethodErrorData`, and `GenerateCardTokenErrorData`
- `payment_type` and `security_length` fields added to the `payment_methods` success event (`PaymentMethodEventData`)
- Unit tests `GenerateCardTokenAnalyticsTest` and `PaymentMethodAnalyticsTest` covering success and error metrics
- `check-changelog` CircleCI job warns when `CHANGELOG.md` has not been updated in the branch — non-blocking, pipeline continues (#205)
- `lib.sh` created with shared helpers (`config_to_module`, `project_ref_to_module`, `artifact_exists`, `bom_published_modules`) used by `check-version-consistency` and `publish-maven` (#204)
- `lint` job runs in parallel with `test-coverage`, providing faster feedback on static analysis without blocking the test pipeline
- Android SDK cached in CI with key `v1-android-sdk-11076708` — download skipped on cache hit, saving setup time on every pipeline run
- `build-artifacts` Collect AARs step now filters by BOM modules via `bom_published_modules`, avoiding collection of non-published modules

### Changed
- `transaction_amount` is no longer nullable in `CardFormSubmitEventData` (Double) and `InstallmentAnalyticsData` (BigDecimal) — callers default to `0.0` when amount is unavailable
- `core-methods` error tracks (`card_issuers`, `identification_types`, `installments`, `payment_methods`, `tokenization`) no longer use the generic `AnalyticsConstants.buildErrorData` / `MetricErrorData` — each endpoint uses its own event-data class with relevant fields
- `metricGenerateCardTokenCallError` signature simplified: `error` is now required, `isSavedCard` removed, and the payload uses the new `GenerateCardTokenErrorData`
- Monolithic `build-test` job split into `lint`, `test-coverage`, `documentation-write`, and `build` for better parallelism and separation of concerns
- `lint` uses `resource_class: large` instead of `xlarge` — detekt and ktlint do not require high memory
- `documentation-write` restricted to `main` branch only — no value generating docs on feature branches
- `build` job removed — `build-artifacts` already covers debug and release AAR compilation for all BOM modules
- `check-changelog` and `check-version-consistency` renamed to `verify-changelog` and `verify-version-consistency` for naming consistency
- `verify-changelog` filter changed to `ignore: main` — runs only on feature branches where the reminder is actionable
- `build-artifacts` and `verify-artifacts` now run on all branches to catch artifact issues before merge
- `save_cache` for Gradle dependencies moved to `lint` job with `when: always` — `lint` always completes before `test-coverage`, ensuring cache is available for downstream jobs
- Git LFS installation removed from all CI jobs — LFS content is not used by any active pipeline step

### Removed
- `error_type` field removed from `SdkInitializerEventData` and the error metric on SDK reconfiguration failures in `ConfigureSdkUseCase` — failures now log only, avoiding duplicate/misleading initialization events

### Fixed
- `check-version-consistency` now derives the list of modules to validate from `sdk-android-bom/build.gradle.kts` via `bom_published_modules`, avoiding false positives on non-published modules (#204)
- Unbound variable errors in bash associative arrays fixed with `${var:-}` pattern (#204)
- `verify-changelog` `git fetch` failure now exits cleanly with a warning instead of producing a false positive
- `verify-changelog` no longer runs on `main` branch, preventing a dependency chain that would block `lint` and all downstream jobs on `main`

## [0.2.1] - 2026-04-24

### Fixed
- `RetrofitServiceFactory` constructor annotated with `@JvmOverloads` — Java callers no longer need to specify all parameters explicitly (#187)
- `mp-extended` module correctly included in the Maven publish pipeline (#185)

### Changed
- Version `0.2.1` released across all modules: `sdk-android`, `bom`, `core`, `core-methods`, `checkout`, `components`, `foundation`, `analytics`, `mp-extended`

## [CI/CD] - 2026-04-23

### Added
- Added `store_artifacts` for Detekt, KtLint and Kover HTML reports under `artifacts/reports/` per module
- Added Gradle dependency cache keyed on `libs.versions.toml` + `build.gradle.kts` + `settings.gradle.kts` with `v1-` prefix for manual invalidation
- Enforced 80% diff coverage threshold via `diff-cover`: only lines added or modified in the PR are checked, avoiding failures on existing legacy code
- Added version consistency check in `publish-maven`: fails if a module version is bumped without bumping its dependents, preventing partial releases

### Changed
- Fixed `store_test_results` to use JUnit XML format — test results now appear in CircleCI UI
- Extracted duplicated Android SDK setup into a reusable `setup-android` command
- Unified artifacts under a single `store_artifacts` with `builds/` and `reports/` subfolders — eliminates duplicate artifact folders
- `publish-maven` halts early when no modules have version changes

## [0.2.0] - 2026-04-17

### Added
- MPExtended module with Device Session ID support (#175)
- `MPExtended` public API for device session retrieval
- Clean architecture layers (data/domain) for MPExtended module
- Koin DI modules for MPExtended (network, datasource, repository, use cases)
- Gson snake_case converter as default in Retrofit

### Changed
- Updated `RetrofitServiceFactory` to support Gson converter
- Updated `PublicKeyInterceptor` logic
- `MercadoPagoSDK` now initializes MPExtended module

## [0.1.7] - 2026-03-30

### Fixed
- Changed card_bin_length from 8 to 6 digits (#149)
- Removed rememberSaveable from PCIFieldState to prevent PCI data serialization (CWE-312) (#135)

### Security
- **CWE-312 Fix**: Prevented PCI data serialization in PCIFieldState

## [0.1.5] - 2026-02-11

### Fixed
- Card token verification (#114)
- Security code verification (#111)
- Removed git lfs fetch (#113)

## [0.1.4] - 2026-02-09

### Fixed
- Security code verification (#111)

## [0.1.3] - 2025-11-11

### Added
- Card payment form creation (#84)
- 3DS agnostic implementation (#65)
- Header component (#85)
- Footer component (#86)
- Input component (#83)
- Tooltip component (#81)
- Button component (#79)
- Meli session id and SDK version (#108)

### Changed
- Updated editorconfig file (#92)

### Fixed
- Analytics tokenization (#73)
- Generate card token card id call (#72)

## [0.1.2] - 2025-09-29

### Fixed
- Removed site ID fetch functionality

## [0.1.1] - 2025-09-26

### Added
- New methods to change public key and countryCode (#80)

## [0.0.9] - 2025-09-23

### Added
- List item component (#77)
- Pill component (#66)
- MPRadioButton component (#67)

### Fixed
- Analytics tokenization (#73)
- Changed cached site id call in repository (#75)
- Fixed site id route (#74)
- Added .first to flow work (#76)

## [0.0.8] - 2025-09-01

### Fixed
- Modified card token generation card ID call (#72)
- Fixed Expiration Date null value on generate card (#70)

## [0.0.7] - 2025-08-07

### Added
- Radio button component (#67)
- Pill component (#66)

### Fixed
- Resolved expiration date null value issue (#70)

## [v0.0.6] - 2025-07-29

### Added
- JvmOverloads annotations
- XML activity example
- Core SDK functionality

## [v0.0.5] - 2025-07-29

### Added
- Foundation modules
- Analytics module
- Components module

## [0.0.4] - 2025-07-29

### Added
- Analytics module

## [0.0.3] - 2025-07-29

### Added
- Components module

## [0.0.2] - 2025-07-29

### Added
- Core module structure

## [0.0.1] - 2025-07-29

### Added
- Initial SDK release
- Basic SDK initialization
- Public key and country code configuration
- Core Methods SDK with identification types support
- Error handling with Result.Error and Result.Success patterns
- Request and validation error types
- Apache License 2.0

---

## Release Notes

### Version Compatibility
- MinSDK 23+
- Jetpack Compose BOM 2024.12.01+
- Kotlin 2.0.0+

### Migration Notes

#### Migrating to 0.1.7
- **BREAKING CHANGE**: Card BIN length has been changed from 8 to 6 digits
- **IMPORTANT**: PCI data is no longer serialized - input will be cleared after configuration changes (device rotation)
- Ensure your implementation accounts for the new 6-digit BIN length
- If you need to preserve PCI data across configuration changes, use ViewModel pattern with PCIFieldState.create()

#### Migrating to 0.1.5
- Security code verification has been fixed
- No breaking changes in public API

#### Migrating to 0.0.9
- Added new UI components (List Item, Pill, RadioButton)
- Site ID fetching has been optimized

### Security Updates

#### 0.1.7
- **CWE-312 Fix**: Removed PCI data serialization vulnerability in PCIFieldState
- Card BIN validation strengthened with minimum 6-digit requirement

### Links
- [GitHub Repository](https://github.com/mercadopago/sdk-android)
- [Documentation](https://mercadopago.github.io/sdk-android/)
- [Apache License 2.0](https://github.com/mercadopago/sdk-android/blob/main/LICENSE.md)

[0.2.0]: https://github.com/mercadopago/sdk-android/releases/tag/v0.2.0
[0.1.7]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.1.7
[0.1.5]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.1.5
[0.1.4]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.1.4
[0.1.3]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.1.3
[0.1.2]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.1.2
[0.1.1]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.1.1
[0.0.9]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.0.9
[0.0.8]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.0.8
[0.0.7]: https://github.com/mercadopago/sdk-android/releases/tag/v.0.0.7
[v0.0.6]: https://github.com/mercadopago/sdk-android/releases/tag/v0.0.6
[v0.0.5]: https://github.com/mercadopago/sdk-android/releases/tag/v0.0.5
[0.0.4]: https://github.com/mercadopago/sdk-android/releases/tag/0.0.4
[0.0.3]: https://github.com/mercadopago/sdk-android/releases/tag/0.0.3
[0.0.2]: https://github.com/mercadopago/sdk-android/releases/tag/0.0.2
[0.0.1]: https://github.com/mercadopago/sdk-android/releases/tag/0.0.1

## [Unreleased]

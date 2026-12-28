/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val QONVERSION_PACKAGE = "Lcom/qonversion/android/sdk/"
internal const val QONVERSION_INTERNAL_PACKAGE = "${QONVERSION_PACKAGE}internal/"
internal const val QONVERSION_PRODUCT_CENTER = "${QONVERSION_INTERNAL_PACKAGE}QProductCenterManager;"
internal const val QONVERSION_INIT_REQUEST = "${QONVERSION_INTERNAL_PACKAGE}dto/request/data/InitRequestData;"
private const val QONVERSION_ENVIRONMENT = "${QONVERSION_INTERNAL_PACKAGE}EnvironmentProvider;"
private const val FETCH_INTERVAL_TO_COMPARISON_WINDOW = 3
private const val CACHE_AGE_BRANCH_WINDOW = 1
private const val TOPIC_REQUEST_PARAMETER_COUNT = 4

internal object CrashlyticsCollectionLogFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("firebase_crashlytics_collection_enabled manifest flag"),
)

internal object CrashlyticsCollectionEnabledFingerprint : Fingerprint(
    classFingerprint = CrashlyticsCollectionLogFingerprint,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(methodCall(returnType = "V", parameters = listOf("Z"))),
)

internal object QonversionCrashReporterFingerprint : Fingerprint(
    definingClass = "${QONVERSION_INTERNAL_PACKAGE}logger/QExceptionManager;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object QonversionFacebookAttributionFingerprint : Fingerprint(
    definingClass = "${QONVERSION_INTERNAL_PACKAGE}QUserPropertiesManager;",
    name = "sendFacebookAttribution",
    returnType = "V",
    parameters = listOf(),
)

internal object QonversionKidsModeFingerprint : Fingerprint(
    definingClass = "${QONVERSION_INTERNAL_PACKAGE}dto/config/PrimaryConfig;",
    name = "isKidsMode",
    returnType = "Z",
    parameters = listOf(),
)

internal object NetworkStatusStartFingerprint : Fingerprint(
    name = "onStart",
    returnType = "V",
    filters = listOf(methodCall(definingClass = "Landroid/net/ConnectivityManager;", name = "requestNetwork")),
)

internal object InAppUpdateCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    strings = listOf("in_app_update_enabled"),
)

internal object InAppUpdateDestroyFingerprint : Fingerprint(
    classFingerprint = InAppUpdateCreateFingerprint,
    name = "onDestroy",
    returnType = "V",
)

internal object QonversionStartRequestFingerprint : Fingerprint(
    definingClass = QONVERSION_PRODUCT_CENTER,
    name = "processInit",
    isStatic = false,
    returnType = "V",
    parameters = listOf(QONVERSION_INIT_REQUEST),
)

internal object QonversionEntitlementCheckFingerprint : Fingerprint(
    definingClass = QONVERSION_PRODUCT_CENTER,
    name = "checkEntitlements",
    isStatic = false,
    returnType = "V",
    parameters = listOf("${QONVERSION_PACKAGE}listeners/QonversionEntitlementsCallback;"),
)

internal object QonversionDeviceIdFingerprint : Fingerprint(
    definingClass = QONVERSION_ENVIRONMENT,
    name = "getDeviceId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object QonversionCarrierFingerprint : Fingerprint(
    definingClass = QONVERSION_ENVIRONMENT,
    name = "getCarrier",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object RemoteConfigFetchFingerprint : Fingerprint(
    strings = listOf("Fetch is throttled. Please wait before calling fetch again: "),
    filters = listOf(
        methodCall(definingClass = "Ljava/util/concurrent/TimeUnit;", name = "toMillis"),
        methodCall(
            definingClass = "Ljava/util/Date;",
            name = "before",
            location = MatchAfterWithin(FETCH_INTERVAL_TO_COMPARISON_WINDOW),
        ),
        opcode(Opcode.IF_EQZ, location = MatchAfterWithin(CACHE_AGE_BRANCH_WINDOW)),
    ),
)

internal object MessagingTopicOperationFingerprint : Fingerprint(
    returnType = "Z",
    isStatic = false,
    strings = listOf("Subscribe to topic: ", "Unsubscribe from topic: "),
    filters = listOf(
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT),
        fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/lang/String;", name = "hashCode", location = MatchAfterImmediately()),
        string("unsubscribe"),
        methodCall(
            parameters = List(TOPIC_REQUEST_PARAMETER_COUNT) { "Ljava/lang/String;" },
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private const val QONVERSION_INTERNAL_PACKAGE = "Lcom/qonversion/android/sdk/internal/"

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

internal object BillingLoggerSendFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("Skipping logging since initialization failed.", "logging failed."),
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

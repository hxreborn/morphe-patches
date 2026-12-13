/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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

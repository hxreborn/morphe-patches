/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val APPS_FLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private const val COMSCORE_ANALYTICS = "Lcom/comscore/Analytics;"

internal object AppsFlyerStartFingerprint : Fingerprint(
    name = "start",
    returnType = "V",
    custom = { _, classDef -> classDef.superclass == APPS_FLYER_LIB },
)

internal object AppsFlyerInitFingerprint : Fingerprint(
    name = "init",
    returnType = APPS_FLYER_LIB,
    custom = { _, classDef -> classDef.superclass == APPS_FLYER_LIB },
)

internal object AppsFlyerLogEventFingerprint : Fingerprint(
    name = "logEvent",
    returnType = "V",
    custom = { _, classDef -> classDef.superclass == APPS_FLYER_LIB },
)

internal object ComScoreStartFingerprint : Fingerprint(
    definingClass = COMSCORE_ANALYTICS,
    returnType = "V",
    filters = listOf(methodCall(definingClass = COMSCORE_ANALYTICS, name = "startNative")),
)

internal object BranchKeyFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("Reading branch key from available sources...")),
)

internal object MoEngageInitialiseFingerprint : Fingerprint(
    parameters = listOf(
        "Lcom/moengage/core/internal/initialisation/InitConfig;",
        "Landroid/app/Application;",
        "Ljava/lang/String;",
    ),
)

internal object AdjustInitFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

internal object SetCrashlyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object SingularInitFingerprint : Fingerprint(
    definingClass = "Lcom/singular/sdk/Singular;",
    name = "init",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Lcom/singular/sdk/SingularConfig;"),
)

internal object SurvicateInitFingerprint : Fingerprint(
    definingClass = "Lcom/survicate/surveys/Survicate;",
    name = "init",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
)

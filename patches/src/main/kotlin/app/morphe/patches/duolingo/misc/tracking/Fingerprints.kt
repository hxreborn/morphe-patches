/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AdjustInstanceInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/AdjustInstance;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

internal object SentryOptionsIsEnabledFingerprint : Fingerprint(
    name = "isEnabled",
    returnType = "Z",
    parameters = listOf(),
    custom = { _, classDef -> classDef.methods.any { it.name == "getDsn" } && classDef.methods.any { it.name == "setDsn" } },
)

internal object FacebookAutoInitEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/UserSettingsManager;",
    name = "getAutoInitEnabled",
    returnType = "Z",
    parameters = listOf(),
)

internal object AnalyticsClientConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Object;", name = "<init>"),
        string("com.google.firebase.analytics.FirebaseAnalytics"),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN),
        string(
            "Disabling data collection. Found google_app_id in strings.xml but Google Analytics for Firebase " +
                "is missing. Add Google Analytics for Firebase to resume data collection.",
        ),
    ),
)

internal object AnalyticsDeactivatedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("firebase_analytics_collection_deactivated")),
)

internal object MeasurementReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurementReceiver;",
    name = "onReceive",
    returnType = "V",
)

internal object MeasurementJobFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurementJobService;",
    name = "onStartJob",
    returnType = "Z",
)

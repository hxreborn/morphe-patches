/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.anytracker.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object CollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/shervinkoushan/anyTracker/App;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
            name = "setCrashlyticsCollectionEnabled",
        ),
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "setAnalyticsCollectionEnabled",
        ),
    ),
)

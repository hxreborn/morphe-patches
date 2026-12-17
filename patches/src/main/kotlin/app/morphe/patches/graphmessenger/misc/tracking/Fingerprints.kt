/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.graphmessenger.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object AppMetricaActivateFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lio/appmetrica/analytics/AppMetrica;",
            name = "activate",
        ),
    ),
)

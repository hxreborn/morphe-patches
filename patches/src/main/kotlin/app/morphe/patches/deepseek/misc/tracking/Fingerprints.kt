/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.tracking

import app.morphe.patcher.Fingerprint

internal object MonitorCrashInitFingerprint : Fingerprint(
    returnType = "Lcom/apm/insight/MonitorCrash;",
    strings = listOf("675113"),
)

internal object AnalyticsInitGateFingerprint : Fingerprint(
    classFingerprint = MonitorCrashInitFingerprint,
    returnType = "Ljava/lang/Object;",
    strings = listOf("call to 'resume' before 'invoke' with coroutine"),
)

internal object TelemetryBatchUploadFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(" events="),
)

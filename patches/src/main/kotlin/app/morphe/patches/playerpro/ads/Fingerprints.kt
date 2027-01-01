/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.playerpro.ads

import app.morphe.patcher.Fingerprint

private object TrialStateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("trial_expired", "trial_expired_popup"),
    isStatic = true,
)

internal object TrialExpiredCheckFingerprint : Fingerprint(
    classFingerprint = TrialStateFingerprint,
    returnType = "Z",
    parameters = listOf("Landroidx/appcompat/app/AppCompatActivity;"),
    isStatic = true,
)

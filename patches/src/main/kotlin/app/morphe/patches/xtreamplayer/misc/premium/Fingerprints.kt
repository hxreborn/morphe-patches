/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xtreamplayer.misc.premium

import app.morphe.patcher.Fingerprint

internal object VerifyLicenseFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf("Landroid/content/Context;", "Ljava/util/function/Consumer;"),
    strings = listOf("run_count", "check"),
)

internal object GuardActivityFingerprint : Fingerprint(
    classFingerprint = VerifyLicenseFingerprint,
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "Z",
)

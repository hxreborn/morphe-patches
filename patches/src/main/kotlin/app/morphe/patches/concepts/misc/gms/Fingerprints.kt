/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.concepts.misc.gms

import app.morphe.patcher.Fingerprint

internal object EducationLicenseCheckStartFingerprint : Fingerprint(
    definingClass = "Lcom/tophatch/concepts/di/BytebotPlay;",
    name = "onStart",
    returnType = "V",
    parameters = emptyList(),
)

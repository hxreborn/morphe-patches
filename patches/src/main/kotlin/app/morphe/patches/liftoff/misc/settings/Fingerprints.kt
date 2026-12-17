/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.liftoff.misc.settings

import app.morphe.patcher.Fingerprint

internal fun applicationOnCreateFingerprint(applicationType: String) = Fingerprint(
    definingClass = applicationType,
    name = "onCreate",
    isStatic = false,
    parameters = emptyList(),
    returnType = "V",
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.misc.preload

import app.morphe.patcher.Fingerprint

internal object PreloadManagerFingerprint : Fingerprint(
    strings = listOf("DefaultPreloadManager wasn't configured with a Cache"),
)

internal object PreloadManagerAddFingerprint : Fingerprint(
    classFingerprint = PreloadManagerFingerprint,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/Integer;"),
)

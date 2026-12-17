/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.devcheck.layout.menu

import app.morphe.patcher.Fingerprint

internal object PrepareMainOptionsMenuFingerprint : Fingerprint(
    definingClass = "Lflar2/devcheck/MainActivity;",
    name = "onPrepareOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
)

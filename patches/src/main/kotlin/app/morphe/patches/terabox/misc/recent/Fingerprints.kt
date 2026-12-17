/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.recent

import app.morphe.patcher.Fingerprint

internal object HomeCardFragmentFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("home_shortcut_tab_edit_click"),
)

internal fun homeViewCreatedFingerprint(fragment: String) = Fingerprint(
    definingClass = fragment,
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

internal fun homeResumeFingerprint(fragment: String) = Fingerprint(
    definingClass = fragment,
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

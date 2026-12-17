/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.startpage

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object InitialTabFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    filters = listOf(
        string("key_last_exit_tab"),
        string("na_launch_ai_home_tab"),
        string("TAB_HOME_CARD"),
    ),
)

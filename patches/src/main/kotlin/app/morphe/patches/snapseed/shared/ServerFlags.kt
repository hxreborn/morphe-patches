/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patches.snapseed.misc.settings.returnEarlyWhenOn

private const val FLAGS_CLASS = "Lcom/google/android/libraries/snapseed/core/PhenotypeConfiguration;"

internal fun forceServerFlags(settings: List<String>, enabled: Boolean, vararg getters: String) =
    getters.forEach {
        Fingerprint(definingClass = FLAGS_CLASS, name = it).method.returnEarlyWhenOn(settings, if (enabled) 1 else 0)
    }

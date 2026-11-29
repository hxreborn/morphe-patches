/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.icons

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.kotlin.returnUnitEarly

@Suppress("unused")
val keepEventIconPatch = patch(
    name = "Keep event icon",
    description = "Keeps the selected event icon after the event ends.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)

    execute {
        returnUnitEarly(EventIconResetFingerprint.method)
    }
}

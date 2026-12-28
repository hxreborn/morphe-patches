/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.longpress

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableLongPressEditingPatch = patch(
    name = "Disable cut and paste on long press",
    description = "Stops the X, C and V keys from cutting, copying and pasting text when held.",
    default = false,
) {
    compatibleWith(AppCompatibilities.RIDMIK_KEYBOARD)

    execute {
        val keyComparisons = KeyLongPressFingerprint.instructionMatches
        KeyLongPressFingerprint.method.removeInstructions(keyComparisons.first().index, keyComparisons.size)
    }
}

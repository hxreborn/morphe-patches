/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.spacebar

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableSpaceBarCursorPatch = patch(
    name = "Disable space bar cursor control",
    description = "Stops the space bar from vibrating and moving the cursor when held.",
    default = false,
) {
    compatibleWith(AppCompatibilities.RIDMIK_KEYBOARD)

    execute {
        val cursorTimerStart = SpaceBarTouchFingerprint.instructionMatches.single()
        SpaceBarTouchFingerprint.method.removeInstruction(cursorTimerStart.index)
    }
}

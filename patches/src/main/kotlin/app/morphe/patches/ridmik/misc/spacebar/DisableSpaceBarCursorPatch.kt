/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.spacebar

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.ridmik.misc.settings.markPatchApplied
import app.morphe.patches.ridmik.misc.settings.patchesSettingsPatch
import app.morphe.patches.ridmik.misc.settings.skipWhenOn
import app.morphe.patches.shared.compat.AppCompatibilities

internal fun skipCursorTimer() {
    val cursorTimerStart = SpaceBarTouchFingerprint.instructionMatches.single().index
    SpaceBarTouchFingerprint.method.skipWhenOn(
        "isSpaceBarCursorDisabled",
        first = cursorTimerStart,
        next = cursorTimerStart + 1,
    )
}

@Suppress("unused")
val disableSpaceBarCursorPatch: Patch = patch(
    name = "Disable space bar cursor control",
    description = "Stops the space bar from vibrating and moving the cursor when held. " +
        "Starts after you turn it on in the Patches menu.",
) {
    compatibleWith(AppCompatibilities.RIDMIK_KEYBOARD)

    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("disableSpaceBarCursor", disableSpaceBarCursorPatch)
        skipCursorTimer()
    }
}

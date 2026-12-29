/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ridmik.misc.longpress

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.ridmik.misc.settings.markPatchApplied
import app.morphe.patches.ridmik.misc.settings.patchesSettingsPatch
import app.morphe.patches.ridmik.misc.settings.skipWhenOn
import app.morphe.patches.shared.compat.AppCompatibilities

internal fun skipLongPressEditing() {
    val keyComparisons = KeyLongPressFingerprint.instructionMatches
    KeyLongPressFingerprint.method.skipWhenOn(
        "isLongPressEditingDisabled",
        first = keyComparisons.first().index,
        next = keyComparisons.last().index + 1,
    )
}

@Suppress("unused")
val disableLongPressEditingPatch: Patch = patch(
    name = "Disable cut and paste on long press",
    description = "Stops the X, C and V keys from cutting, copying and pasting text when held.",
) {
    compatibleWith(AppCompatibilities.RIDMIK_KEYBOARD)

    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("disableLongPressEditing", disableLongPressEditingPatch)
        skipLongPressEditing()
    }
}

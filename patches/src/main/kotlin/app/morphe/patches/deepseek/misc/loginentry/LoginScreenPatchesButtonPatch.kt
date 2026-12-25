/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.loginentry

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val loginScreenPatchesButtonPatch: Patch = patch(
    name = "Open patches from sign-in",
    description = "Adds a Patches button at the top left of the first sign-in screen that opens the patches menu " +
        "before you sign in. The button appears on that screen only.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(loginEntryHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("loginScreenPatchesButton", loginScreenPatchesButtonPatch)
    }
}

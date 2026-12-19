/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.updates

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.DEEPSEEK_SETTINGS_CLASS
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.kotlin.returnUnitEarlyWhen

private const val DISABLE_UPDATE_PROMPTS_CALL = "$DEEPSEEK_SETTINGS_CLASS->disableUpdatePrompts()Z"

@Suppress("unused")
val disableUpdatePromptsPatch: Patch = patch(
    name = "Disable update prompts",
    description = "Skips the automatic update check and its dialog at launch and during chats. " +
        "Leaves Check for updates in Settings and the Update Required dialog working.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("disableUpdatePrompts", disableUpdatePromptsPatch)
        returnUnitEarlyWhen(AutomaticUpdateCheckFingerprint.method, DISABLE_UPDATE_PROMPTS_CALL)
    }
}

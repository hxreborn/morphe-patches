/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.quota

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekQuotaExtensionPatch

private const val MESSAGE_LIMITS_CLASS = "Lapp/hxreborn/extension/deepseek/quota/MessageLimits;"

@Suppress("unused")
val liftEditAndRegenerateLimitsPatch: Patch = patch(
    name = "Lift edit and regenerate limits",
    description = "Removes the app cap on editing messages and regenerating replies. The server can still refuse.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekQuotaExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("liftEditAndRegenerateLimits", liftEditAndRegenerateLimitsPatch)
        MessageVersionCountFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $MESSAGE_LIMITS_CLASS->liftEditAndRegenerateLimits()Z
                move-result v0
                if-eqz v0, :stock
                const/4 v0, 0x0
                return v0
                :stock
                nop
            """,
        )
    }
}

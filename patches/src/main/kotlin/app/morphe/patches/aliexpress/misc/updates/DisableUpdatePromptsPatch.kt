/*
 * Copyright (C) 2026 Quantro100
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from Quantro100/Morphe-patches:
 * https://github.com/Quantro100/Morphe-patches/commit/f384d233384d2bc3d63d9f5011507f774d586b6f
 * Commit f384d233384d2bc3d63d9f5011507f774d586b6f (2026-06-02),
 * patches/src/main/kotlin/app/morphe/patches/aliexpress/updates/DisableForcedUpdatesPatch.kt
 */
package app.morphe.patches.aliexpress.misc.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.aliexpress.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PATCH_SETTINGS_CLASS = "Lapp/hxreborn/extension/aliexpress/PatchSettings;"

@Suppress("unused")
val disableUpdatePromptsPatch: Patch = patch(
    name = "Disable update prompts",
    description = "Removes automatic update dialogs. The Version row in Settings still checks manually.",
) {
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(spoofSignaturePatch)

    execute {
        markPatchApplied("disableUpdatePrompts", disableUpdatePromptsPatch)
        UpdateDialogFingerprint.match().let { match ->
            val (newVersionRead) = match.instructionMatches
            val newVersion = newVersionRead.getInstruction<TwoRegisterInstruction>().registerA
            match.method.addInstructions(
                newVersionRead.index + 1,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->disableUpdatePrompts()Z
                    move-result t0
                    if-eqz t0, :offer_update
                    const/4 v$newVersion, 0x0
                    :offer_update
                """,
            )
        }
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.PLAIN_FONT
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.misc.settings.skipWhenOff
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val plainFontPatch: Patch = patch(
    name = "Plain font",
    description = "Replaces the typewriter font in menus and tools with the app's plain font.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("plainFont", plainFontPatch)
        listOf(MenuFontFingerprint, SliderFontFingerprint).forEach {
            val font = it.instructionMatches.single()
            val register = "v${font.getInstruction<OneRegisterInstruction>().registerA}"
            it.method.addInstructionsWithLabels(
                font.index,
                """
                    ${skipWhenOff(PLAIN_FONT, register, "host")}
                    const $register, ${resourceId(ResourceType.FONT, "geist")}
                    goto :load
                """,
                ExternalLabel("host", it.method.getInstruction(font.index)),
                ExternalLabel("load", it.method.getInstruction(font.index + 1)),
            )
        }
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.theme.accent

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekThemeExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.Opcode

private const val ACCENT_THEME_CLASS = "Lapp/hxreborn/extension/deepseek/theme/AccentTheme;"

private const val ACCENT_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/theme/AccentRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private val COLOR_PACKER_OPCODES = listOf(
    Opcode.CONST_16,
    Opcode.SHL_LONG_2ADDR,
    Opcode.SGET,
    Opcode.RETURN_WIDE,
)

@Suppress("unused")
val customAccentColorPatch: Patch = patch(
    name = "Custom accent color",
    description = "Replaces the stock blue on buttons and chips with a preset color you pick, " +
        "in light and dark mode.",
    default = false,
) {
    compatibleWith(AppCompatibilities.DEEPSEEK)
    dependsOn(deepseekThemeExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customAccentColor", customAccentColorPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCustomAccentRow", ACCENT_ROW_CLASS)

        val colorPacker = ColorPackerFingerprint.method
        val opcodes = colorPacker.instructions.map { it.opcode }.toList()
        if (opcodes != COLOR_PACKER_OPCODES) {
            throw PatchException(
                "Color packer ${colorPacker.name} has opcodes $opcodes, expected $COLOR_PACKER_OPCODES",
            )
        }
        colorPacker.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $ACCENT_THEME_CLASS->accent(J)J
                move-result-wide p0
            """,
        )
    }
}

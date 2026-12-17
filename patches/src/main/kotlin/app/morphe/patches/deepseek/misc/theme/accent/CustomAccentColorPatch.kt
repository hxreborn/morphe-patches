/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.theme.accent

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekThemeExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub

private const val ACCENT_THEME_CLASS = "Lapp/hxreborn/extension/deepseek/theme/AccentTheme;"

private const val ACCENT_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/theme/AccentRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val customAccentColorPatch: Patch = patch(
    name = "Custom accent color",
    description = "Replaces the stock blue on buttons and chips with a preset color you pick, " +
        "in light and dark mode.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekThemeExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("customAccentColor", customAccentColorPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addCustomAccentRow", ACCENT_ROW_CLASS)

        ColorToArgbFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $ACCENT_THEME_CLASS->accentPacked(J)J
                move-result-wide p0
            """,
        )
    }
}

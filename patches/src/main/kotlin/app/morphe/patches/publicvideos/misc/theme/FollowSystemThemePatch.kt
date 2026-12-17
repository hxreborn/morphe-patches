/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

private val THEME_MODE_READ_COUNT = 1..2

private const val THEME_MODE_LIGHT = 1

private const val THEME_MODE_DARK = 2

private const val MODE_NIGHT_FOLLOW_SYSTEM = -1

private const val UI_MODE_NIGHT_MASK = 0x30

private const val UI_MODE_NIGHT_YES = 0x20

@Suppress("unused")
val followSystemThemePatch = patch(
    name = "Follow system theme",
    description = "Switches the app between light and dark with the system theme. " +
        "The app's Night Mode setting has no effect.",
) {
    compatibleWith(AppCompatibilities.PUBLIC)

    execute {
        ThemeModeReadFingerprint.matchAll(THEME_MODE_READ_COUNT).forEach { match ->
            val (lightValue, darkValue) = if (match.method.returnType == "I") {
                THEME_MODE_LIGHT to THEME_MODE_DARK
            } else {
                0 to 1
            }
            match.method.addInstructions(
                0,
                """
                    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;
                    move-result-object v0
                    invoke-virtual { v0 }, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
                    move-result-object v0
                    iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
                    and-int/lit8 v0, v0, $UI_MODE_NIGHT_MASK
                    const/16 v1, $UI_MODE_NIGHT_YES
                    if-ne v0, v1, :system_light
                    const/4 v0, $darkValue
                    return v0
                    :system_light
                    const/4 v0, $lightValue
                    return v0
                """,
            )
        }

        SetDefaultNightModeFingerprint.method.addInstruction(
            0,
            "const/4 p0, $MODE_NIGHT_FOLLOW_SYSTEM",
        )
    }
}

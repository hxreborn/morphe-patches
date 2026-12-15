/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.hiddensettings.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.hiddensettings.misc.settings.markPatchApplied
import app.morphe.patches.hiddensettings.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val THEME_CLASS = "Lapp/hxreborn/extension/hiddensettings/theme/AmoledLibrary;"
private const val EDITS_ASSET = "assets/hx_hiddensettings/amoled_theme"

internal val DARK_SURFACE_COLORS = listOf(
    0xff1e1f25.toInt(),
    0xff121416.toInt(),
    0xff1e2128.toInt(),
    0xff15171c.toInt(),
)

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Adds a setting that makes the background, cards, app bar, navigation bar, drawer and bottom " +
        "sheets pure black in dark mode. Find it in the hxreborn patches menu: long-press the app icon or " +
        "open the app info screen.",
) {
    compatibleWith(AppCompatibilities.HIDDEN_SETTINGS)
    availability(requireArm64StandardInstall)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("amoledTheme", amoledThemePatch)
        val library = dartAotLibrary().readBytes()
        val edits = DARK_SURFACE_COLORS.flatMap { library.blackColorEdits(it) }
        val asset = resourceFile(EDITS_ASSET)
        asset.parentFile.mkdirs()
        asset.outputStream().use { edits.writeEditTable(it, library) }
        FlutterInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $THEME_CLASS->prepare(Landroid/content/Context;[Ljava/lang/String;)[Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}

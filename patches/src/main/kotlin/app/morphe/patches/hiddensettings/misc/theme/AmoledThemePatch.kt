/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
private const val EDITS_DIRECTORY = "assets/hx_hiddensettings"
private const val BLACK = 0xff000000.toInt()
private const val ALPHA_MASK = 0xff000000.toInt()
private const val CHANNEL_MASK = 0xff
private const val DIM_DIVISOR = 2
private val RGB_SHIFTS = listOf(16, 8, 0)

internal val BACKGROUND_COLORS = listOf(0xff121416.toInt(), 0xff15171c.toInt())
internal val SURFACE_COLORS = listOf(0xff1e1f25.toInt(), 0xff1e2128.toInt())

internal fun dimmed(argb: Int) = RGB_SHIFTS.fold(argb and ALPHA_MASK) { color, shift ->
    color or ((argb ushr shift and CHANNEL_MASK) / DIM_DIVISOR shl shift)
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Adds a setting that makes the background, app bar and navigation bar pure black in dark mode. " +
        "Cards, the drawer and bottom sheets go black, dim or keep their color. " +
        "Find it in the app's Settings under hxreborn patches.",
) {
    compatibleWith(AppCompatibilities.HIDDEN_SETTINGS)
    availability(requireArm64StandardInstall)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("amoledTheme", amoledThemePatch)
        val library = dartAotLibrary().readBytes()
        fun writeEdits(name: String, colors: List<Int>, replacement: (Int) -> Int) {
            val asset = resourceFile("$EDITS_DIRECTORY/$name")
            asset.parentFile.mkdirs()
            asset.outputStream().use { stream ->
                colors.flatMap { library.colorEdits(it, replacement(it)) }.writeEditTable(stream, library)
            }
        }
        writeEdits("amoled_background", BACKGROUND_COLORS) { BLACK }
        writeEdits("amoled_surfaces_black", SURFACE_COLORS) { BLACK }
        writeEdits("amoled_surfaces_dimmed", SURFACE_COLORS, ::dimmed)
        FlutterInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $THEME_CLASS->prepare(Landroid/content/Context;[Ljava/lang/String;)[Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}

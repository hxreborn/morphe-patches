/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.theme

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.duolingo.misc.settings.DUOLINGO_EXTENSION_PACKAGE
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.childElementsSequence
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val AMOLED_THEME_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}theme/AmoledTheme;"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val STOCK_NIGHT_COLORS_ASSET = "assets/hx_duolingo_stock_night.arsc"
private const val PAGE_SITE_COUNT = 2

private val BLACK_PAGE_COLOR_VALUES = mapOf(
    "juicySnow" to "#000000",
    "juicySnow50" to "#80000000",
    "juicySnow70" to "#b3000000",
)

private fun replaceNightPageColors(): List<NightColor> = document(NIGHT_COLORS).use { document ->
    val colors = document.getNode("resources").childElementsSequence()
        .filter { it.tagName == "color" && it.getAttribute("name") in BLACK_PAGE_COLOR_VALUES }
        .associateBy { it.getAttribute("name") }
    val missing = BLACK_PAGE_COLOR_VALUES.keys - colors.keys
    if (missing.isNotEmpty()) {
        throw PatchException("Dark theme colors not found in $NIGHT_COLORS: $missing")
    }
    val stockColors = colors.map { (name, color) ->
        NightColor(resourceId(ResourceType.COLOR, name).toInt(), name, parseColor(name, color.textContent))
    }
    colors.forEach { (name, color) -> color.textContent = BLACK_PAGE_COLOR_VALUES.getValue(name) }
    stockColors
}

private fun Match.transformPageLiteral(transform: String) {
    val (page) = instructionMatches
    val literal = page.getInstruction<OneRegisterInstruction>()
    val register = literal.registerA
    val wide = literal.opcode.setsWideRegister()
    val lastRegister = if (wide) register + 1 else register
    val type = if (wide) "J" else "I"
    val moveResult = if (wide) "move-result-wide" else "move-result"
    method.addInstructionsAtControlFlowLabel(
        page.index + 1,
        """
            invoke-static/range { v$register .. v$lastRegister }, $AMOLED_THEME_CLASS->$transform($type)$type
            $moveResult v$register
        """,
    )
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("amoledDarkTheme", amoledThemePatch)

        val stockColors = replaceNightPageColors()
        resourceFile(STOCK_NIGHT_COLORS_ASSET, copy = false)
            .writeBytes(nightColorTable(packageMetadata.packageName, stockColors))

        DarkPaletteFingerprint.match().transformPageLiteral("pageColor")
        DarkScrimFingerprint.match().transformPageLiteral("scrimColor")
        DarkOrLightPageFingerprint.matchAll(PAGE_SITE_COUNT..PAGE_SITE_COUNT)
            .forEach { it.transformPageLiteral("pageColor") }
    }
}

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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.childElementsSequence
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val PAGE_SITE_COUNT = 2
private const val BLACK = 0xff000000L
private const val BLACK_SCRIM = 0xcc000000L

private val BLACK_PAGE_COLOR_VALUES = mapOf(
    "juicySnow" to "#000000",
    "juicySnow50" to "#80000000",
    "juicySnow70" to "#b3000000",
)

private fun setNightPageColorsBlack() {
    document(NIGHT_COLORS).use { document ->
        val colors = document.getNode("resources").childElementsSequence()
            .filter { it.tagName == "color" && it.getAttribute("name") in BLACK_PAGE_COLOR_VALUES }
            .toList()
        val missing = BLACK_PAGE_COLOR_VALUES.keys - colors.map { it.getAttribute("name") }.toSet()
        if (missing.isNotEmpty()) {
            throw PatchException("Dark theme colors not found in $NIGHT_COLORS: $missing")
        }
        colors.forEach { it.textContent = BLACK_PAGE_COLOR_VALUES.getValue(it.getAttribute("name")) }
    }
}

private fun Match.replacePageLiteral(color: Long) {
    val (page) = instructionMatches
    val literal = page.getInstruction<OneRegisterInstruction>()
    val register = literal.registerA
    val replacement = if (literal.opcode.setsWideRegister()) {
        "const-wide v$register, ${color}L"
    } else {
        "const v$register, ${color.toInt()}"
    }
    method.replaceInstruction(page.index, replacement)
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

        setNightPageColorsBlack()

        DarkPaletteFingerprint.match().replacePageLiteral(BLACK)
        DarkScrimFingerprint.match().replacePageLiteral(BLACK_SCRIM)
        DarkOrLightPageFingerprint.matchAll(PAGE_SITE_COUNT..PAGE_SITE_COUNT)
            .forEach { it.replacePageLiteral(BLACK) }
    }
}

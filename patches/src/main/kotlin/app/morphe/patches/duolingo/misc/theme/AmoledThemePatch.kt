/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.duolingo.misc.theme

import app.morphe.patcher.Match
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.duolingo.misc.settings.DUOLINGO_EXTENSION_PACKAGE
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.childElementsSequence
import app.morphe.util.getNode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val AMOLED_THEME_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}theme/AmoledTheme;"
private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val BLACK_PAGE_COLORS = "res/values-night-wheel/colors.xml"
private const val PAGE_SITE_COUNT = 2

private val BLACK_PAGE_COLOR_VALUES = mapOf(
    "juicySnow" to "#000000",
    "juicySnow50" to "#80000000",
    "juicySnow70" to "#b3000000",
)

private fun addBlackPageColors() {
    val declared = document(NIGHT_COLORS).use { document ->
        document.getNode("resources").childElementsSequence()
            .filter { it.tagName == "color" }
            .map { it.getAttribute("name") }
            .toSet()
    }

    val missing = BLACK_PAGE_COLOR_VALUES.keys - declared
    if (missing.isNotEmpty()) {
        throw PatchException("Dark theme colors not found in $NIGHT_COLORS: $missing")
    }

    val colors = BLACK_PAGE_COLOR_VALUES.entries.joinToString("\n") { (name, value) ->
        "    <color name=\"$name\">$value</color>"
    }
    resourceFile(BLACK_PAGE_COLORS).apply { parentFile.mkdirs() }
        .writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n$colors\n</resources>\n")
}

private fun Match.transformPageLiteral(transform: String, wide: Boolean) {
    val (page) = instructionMatches
    val register = page.getInstruction<OneRegisterInstruction>().registerA
    val last = if (wide) register + 1 else register
    val move = if (wide) "move-result-wide" else "move-result"
    method.addInstructionsAtControlFlowLabel(
        page.index + 1,
        """
            invoke-static/range { v$register .. v$last }, $AMOLED_THEME_CLASS->$transform
            $move v$register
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

        addBlackPageColors()

        val (superCall) = BaseActivityAttachBaseContextFingerprint.instructionMatches
        BaseActivityAttachBaseContextFingerprint.method.addInstructionsAtControlFlowLabel(
            superCall.index,
            """
                invoke-static { p1 }, $AMOLED_THEME_CLASS->withBlackPages(Landroid/content/Context;)Landroid/content/Context;
                move-result-object p1
            """,
        )

        DarkPaletteFingerprint.match().transformPageLiteral("pageColor(J)J", wide = true)
        DarkScrimFingerprint.match().transformPageLiteral("scrimColor(J)J", wide = true)
        DarkOrLightPageFingerprint.matchAll(PAGE_SITE_COUNT..PAGE_SITE_COUNT)
            .sortedByDescending { it.instructionMatches.first().index }
            .forEach { it.transformPageLiteral("pageColor(I)I", wide = false) }
    }
}

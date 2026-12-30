/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moonreader.misc.menubars

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val fixTransparentMenuBarsPatch = patch(
    name = "Fix transparent menu bars",
    description = "Keeps the menu bars and their icons visible when you return to an open book " +
        "after Android ended the app in the background.",
) {
    compatibleWith(AppCompatibilities.MOON_READER)

    execute {
        val initDynamicColors = InitDynamicColorsFingerprint.originalMethod
        val dynamicColorsLoaded = InitDynamicColorsFingerprint.instructionMatches.last()
            .instruction.getReference<FieldReference>()!!
        val match = ReaderOnCreateFingerprint.match()
        val afterOptionsLoaded = match.instructionMatches.last().index + 1
        val hasDynamicColors = match.method.findFreeRegister(afterOptionsLoaded)

        match.method.addInstructions(
            afterOptionsLoaded,
            """
                sget-boolean v$hasDynamicColors, $dynamicColorsLoaded
                if-nez v$hasDynamicColors, :colors_ready
                invoke-static { p0 }, $initDynamicColors
                :colors_ready
                nop
            """,
        )
    }
}

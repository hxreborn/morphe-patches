/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.startpage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val START_PAGE_CLASS = "Lapp/hxreborn/extension/terabox/navigation/StartPage;"

@Suppress("unused")
val startPagePatch: Patch = patch(
    name = "Start page",
    description = "Opens TeraBox on Home or Files.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    val startPage by stringOption(
        key = "startPage",
        default = "HOME",
        values = mapOf("Home" to "HOME", "Files" to "FILES"),
        title = "Start page",
        description = "The tab shown at launch until another is chosen in the patches menu.",
        required = true,
    )

    execute {
        markPatchApplied("startPage", startPagePatch)
        mutableClassDefBy(START_PAGE_CLASS).methods.single { it.name == "defaultStartPage" }.returnEarly(startPage!!)

        InitialTabFingerprint.match().let { initialTab ->
            val defaultTab = initialTab.instructionMatches.last()
            val register = defaultTab.getInstruction<OneRegisterInstruction>().registerA
            initialTab.method.addInstructions(
                defaultTab.index + 1,
                """
                    invoke-static { v$register }, $START_PAGE_CLASS->startTab(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """,
            )
        }
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val START_ACTIVITY =
    "Lapp/hxreborn/extension/localsend/settings/PatchesRowLink;->startActivity(Landroid/app/Activity;Landroid/content/Intent;)V"

@Suppress("unused")
val patchesRowPatch: Patch = patch(
    name = "Patches menu in Settings",
    description = "Adds a \"hxreborn patches\" row to LocalSend's Settings tab that opens the patches menu.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("patchesRow", patchesRowPatch)
        val launch = LaunchUrlFingerprint.match()
        val index = launch.instructionMatches.single().index
        val call = launch.method.implementation!!.instructions.elementAt(index) as FiveRegisterInstruction
        launch.method.replaceInstruction(
            index,
            "invoke-static { v${call.registerC}, v${call.registerD} }, $START_ACTIVITY",
        )
        val library = dartAotLibrary()
        library.writeBytes(library.readBytes().apply { addPatchesRow() })
    }
}

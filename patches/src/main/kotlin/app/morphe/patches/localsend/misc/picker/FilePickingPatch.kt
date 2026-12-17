/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.picker

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.localsendPickerExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val FILE_PICKING = "Lapp/hxreborn/extension/localsend/picker/FilePicking;"
private const val TAKE_PERSISTABLE =
    "$FILE_PICKING->takePersistableUriPermission(Landroid/content/ContentResolver;Landroid/net/Uri;I)V"
private const val START_PICKER = "$FILE_PICKING->startPicker(Landroid/app/Activity;Landroid/content/Intent;I)V"
private const val QUERY_DOCUMENT = "$FILE_PICKING->queryDocument(Landroid/content/ContentResolver;" +
    "Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)" +
    "Landroid/database/Cursor;"

private fun MutableMethod.redirectToStatic(index: Int, target: String) {
    val smali = when (val call = getInstruction(index)) {
        is FiveRegisterInstruction -> {
            val registers = listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
                .take(call.registerCount)
                .joinToString { "v$it" }
            "invoke-static { $registers }, $target"
        }
        is RegisterRangeInstruction -> {
            val last = call.startRegister + call.registerCount - 1
            "invoke-static/range { v${call.startRegister} .. v$last }, $target"
        }
        else -> throw PatchException("Unexpected call instruction ${call.opcode} at $index in $this")
    }
    replaceInstruction(index, smali)
}

private fun Match.redirectCalls(vararg targets: String) {
    check(instructionMatches.size == targets.size) { "Expected ${targets.size} calls, found ${instructionMatches.size}" }
    instructionMatches.zip(targets).forEach { (instruction, target) -> method.redirectToStatic(instruction.index, target) }
}

@Suppress("unused")
val filePickingPatch: Patch = patch(
    name = "Fix file and folder picker",
    description = "Fixes picking files and folders on phones whose file manager returns incomplete file details " +
        "or refuses permanent access. Shows a message instead of crashing when no file manager is installed.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(localsendPickerExtensionPatch, addResourcesPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("filePicking", filePickingPatch)
        addAppResources("localsend")
        PickResultFingerprint.match().redirectCalls(TAKE_PERSISTABLE, QUERY_DOCUMENT, TAKE_PERSISTABLE, TAKE_PERSISTABLE)
        PickerLaunchFingerprint.match().redirectCalls(START_PICKER, START_PICKER, START_PICKER)
    }
}

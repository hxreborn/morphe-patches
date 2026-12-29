/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.overwrite

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.localsend.misc.settings.SwitchHooks
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.Arm64.INSTRUCTION_BYTES
import app.morphe.patches.shared.misc.dart.NativeFunction
import app.morphe.patches.shared.misc.dart.NativeMethods
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.readInt

private const val TRAVERSAL_STRING = "Path traversal detected"
private const val COMPARE_ENTITY_TYPE = 0x6b10001f
private const val CONDITIONAL_BRANCH_MASK = 0xff00001f.toInt()
private const val BRANCH_IF_EQUAL = 0x54000000
private const val FILE_EXISTS_HOOK_SLOT = 0
private const val USE_NAME_SLOT = 1
private const val TRY_NEXT_NAME_SLOT = 2

private fun ByteArray.fileTypeChecks(function: NativeFunction) =
    (function.start until function.end - INSTRUCTION_BYTES step INSTRUCTION_BYTES).filter {
        readInt(it) == COMPARE_ENTITY_TYPE &&
            readInt(it + INSTRUCTION_BYTES) and CONDITIONAL_BRANCH_MASK == BRANCH_IF_EQUAL
    }

private fun ByteArray.replaceExistingFiles() {
    val methods = NativeMethods(this)
    val naming = methods.matching(TRAVERSAL_STRING).singleOrNull { fileTypeChecks(it).size == 1 }
        ?: throw PatchException("Expected one file naming function with a file type check")
    val exit = fileTypeChecks(naming).single() + INSTRUCTION_BYTES
    val target = exit + Arm64.conditionalBranchOffsetWords(readInt(exit)) * INSTRUCTION_BYTES
    if (target <= exit || target >= naming.end) throw PatchException("Expected the loop exit inside the file naming function")
    SwitchHooks(this, "replace_existing_files").apply {
        fillBranch(USE_NAME_SLOT, target)
        fillBranch(TRY_NEXT_NAME_SLOT, exit + INSTRUCTION_BYTES)
        branch(exit, FILE_EXISTS_HOOK_SLOT)
    }
}

@Suppress("unused")
val replaceExistingFilesPatch: Patch = patch(
    name = "Overwrite files with same name",
    description = "Saves a received file over a file with the same name instead of adding a number to its name. " +
        "Applies to the Downloads folder and other folders on the phone's storage but not to a folder picked with " +
        "the system file manager.",
    default = false,
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("replaceExistingFiles", replaceExistingFilesPatch)
        val library = dartAotLibrary()
        library.writeBytes(library.readBytes().apply { replaceExistingFiles() })
    }
}

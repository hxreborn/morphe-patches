/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.xplore.misc.shortcut

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.xplore.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.xplore.misc.pairip.restoreVirtualizedMethodsPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val fixFolderShortcutsPatch = patch(
    name = "Fix folder shortcuts",
    description = "Opens the chosen folder from its home screen shortcut when Single pane is on.",
) {
    compatibleWith(AppCompatibilities.XPLORE)
    dependsOn(restoreVirtualizedMethodsPatch, spoofSignaturePatch)

    execute {
        openShortcutFolder()
    }
}

internal fun openShortcutFolder() {
    OpenShortcutFingerprint.match().apply {
        val (_, _, _, clearPath, readPath) = instructionMatches
        val path = clearPath.getInstruction<OneRegisterInstruction>().registerA
        val read = readPath.getInstruction<FiveRegisterInstruction>()
        method.replaceInstruction(
            clearPath.index,
            "invoke-virtual { v${read.registerC}, v${read.registerD} }, ${descriptor(readPath.methodReference)}",
        )
        method.addInstruction(clearPath.index + 1, "move-result-object v$path")
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.grammarly.suggestions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.grammarly.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.grammarlyExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val UNLOCK =
    "Lapp/hxreborn/extension/grammarly/suggestions/LockedSuggestions;->unlock(Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val unlockProSuggestionsPatch = patch(
    name = "Unlock Pro suggestions",
    description = "Shows the full text of Pro writing suggestions and lets you apply them.",
) {
    compatibleWith(AppCompatibilities.GRAMMARLY)
    dependsOn(restoreVirtualizedMethodsPatch, removePairipProtectionPatch, grammarlyExtensionPatch)

    execute {
        val (_, decodeCall) = ReadSocketMessageFingerprint.instructionMatches
        val message = decodeCall.getInstruction<FiveRegisterInstruction>().registerE
        ReadSocketMessageFingerprint.method.addInstructions(
            decodeCall.index,
            """
                invoke-static/range { v$message .. v$message }, $UNLOCK
                move-result-object v$message
            """,
        )
    }
}

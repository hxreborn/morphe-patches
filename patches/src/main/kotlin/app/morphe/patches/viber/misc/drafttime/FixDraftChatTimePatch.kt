/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.drafttime

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberFixDraftChatTimeExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/viber/chats/DraftChatTime;"
private const val MESSAGE_DATE_COLUMN_INDEX = 2
private const val STUB_REGISTERS = 3

@Suppress("unused")
val fixDraftChatTimePatch: Patch = patch(
    name = "Fix chat time after draft",
    description = "Restores a chat's last message time and list position when you delete its draft.",
) {
    dependsOn(viberFixDraftChatTimeExtensionPatch, spoofSignaturePatch)
    compatibleWith(AppCompatibilities.VIBER)

    execute {
        markPatchApplied("fixDraftChatTime", fixDraftChatTimePatch)
        val extension = mutableClassDefBy(EXTENSION_CLASS)
        LastMessageDateFingerprint.match().apply {
            val (queryCall) = instructionMatches
            val query = queryCall.instruction.getReference<MethodReference>()!!
            extension.replaceStub(
                "query",
                STUB_REGISTERS,
                """
                    check-cast p0, ${query.definingClass}
                    invoke-virtual { p0, p1, p2 }, ${descriptor(query)}
                    move-result-object p0
                    return-object p0
                """,
            )
            extension.replaceStub(
                "queryLastMessageDate",
                STUB_REGISTERS,
                """
                    const/4 v0, $MESSAGE_DATE_COLUMN_INDEX
                    invoke-static { v0, p0, p1 }, ${descriptor(method)}
                    move-result-object v0
                    return-object v0
                """,
            )
        }
        DraftSaveFingerprint.match().apply {
            val (_, updateCall) = instructionMatches
            val call = updateCall.instruction as FiveRegisterInstruction
            method.addInstruction(
                updateCall.index,
                "invoke-static { v${call.registerC}, v${call.registerE}, v${call.registerG} }, " +
                    "$EXTENSION_CLASS->restoreLastMessageTime(Ljava/lang/Object;Landroid/content/ContentValues;[Ljava/lang/String;)V",
            )
        }
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.invite

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CHATS_TABLE = "chats_new"
private const val INVITE_ENTRY_ID = "entrance.inviteFriends"

@Suppress("unused")
val hideInvitePromptsPatch = patch(
    name = "Hide invite prompts",
    description = "Hides the invite friends dialog, the invite entry in the chat list, the call sharing banner " +
        "and the Invite to Official imo dialog for unregistered numbers.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        inviteDialogCooldownFingerprint().match().apply {
            val (_, _, lastShown) = instructionMatches
            val register = lastShown.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                lastShown.index + 1,
                """
                    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                    move-result-wide v$register
                """,
            )
        }

        inviteChatEntryFingerprint().match().apply {
            val (deleteRowsCall, _, _, entranceClosedResult) = instructionMatches
            val deleteRows = deleteRowsCall.methodReference
            val closed = entranceClosedResult.getInstruction<OneRegisterInstruction>().registerA
            val insertIndex = entranceClosedResult.index + 1
            method.addInstructions(
                insertIndex,
                """
                    const-string t0, "$CHATS_TABLE"
                    const-string t1, "buid=?"
                    const-string t2, "$INVITE_ENTRY_ID"
                    filled-new-array { t2 }, [Ljava/lang/String;
                    move-result-object t2
                    const/4 t3, 0x1
                    invoke-static { t0, t1, t2, t3 }, $deleteRows
                    const/4 v$closed, 0x1
                """,
            )
        }

        CallShareGuideFingerprint.method.returnEarly(false)
        ContactsInviteFingerprint.method.returnEarly(false)
        DownloadFreeImoDialogFingerprint.methodUnlessRetired()?.returnEarly(false)
        DownloadFreeImoTipsFingerprint.method.returnEarly(false)
        DownloadFreeImoTips2Fingerprint.method.returnEarly(false)
    }
}

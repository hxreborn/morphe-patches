/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.conversation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.MAIL_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.smali.argumentRegister
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

private const val MESSAGE_ORDER_CLASS = "Lapp/hxreborn/extension/protonmail/conversation/MessageOrder;"

@Suppress("unused")
val showNewestMessageFirstPatch: Patch = patch(
    name = "Show newest message first",
    description = "Shows the newest message at the top of a conversation. Turn it on in the patches menu.",
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(MAIL_SETTINGS_CLASS, "newestMessageFirst", showNewestMessageFirstPatch)

        val conversation = ConversationMessagesFingerprint.match()
        val toImmutableList = conversation.instructionMatches.last()
        val oldestFirst = toImmutableList.getInstruction<Instruction>().argumentRegister(0)
        conversation.method.addInstructions(
            toImmutableList.index,
            """
                invoke-static { v$oldestFirst }, $MESSAGE_ORDER_CLASS->arrange(Ljava/lang/Iterable;)Ljava/lang/Iterable;
                move-result-object v$oldestFirst
            """,
        )

        val content = MessagesContentFingerprint.match()
        val lastOrNull = content.instructionMatches.last()
        val shownMessages = lastOrNull.getInstruction<Instruction>().argumentRegister(0)
        content.method.replaceInstruction(
            lastOrNull.index,
            "invoke-static/range { v$shownMessages .. v$shownMessages }, " +
                "$MESSAGE_ORDER_CLASS->newest(Ljava/util/List;)Ljava/lang/Object;",
        )
    }
}

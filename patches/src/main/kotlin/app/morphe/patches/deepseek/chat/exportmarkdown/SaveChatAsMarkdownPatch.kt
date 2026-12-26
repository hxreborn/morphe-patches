/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.exportmarkdown

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.deepseek.chat.menu.ChatSessionFingerprint
import app.morphe.patches.deepseek.chat.menu.MessageTextFingerprint
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOST_CHAT_CLASS = "Lapp/hxreborn/extension/deepseek/chat/exportmarkdown/HostChat;"

private const val MESSAGES_STUB_REGISTERS = 2

private const val GETTER_STUB_REGISTERS = 2

@Suppress("unused")
val saveChatAsMarkdownFilePatch: Patch = patch(
    name = "Save chat as Markdown file",
    description = "Adds a Save chat row to the long-press menu of a message. " +
        "Saves the open chat as a Markdown file you choose, or copies it as Markdown. " +
        "Leaves out reasoning and attachments.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(messageMenuHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("saveChatAsMarkdown", saveChatAsMarkdownFilePatch)
        val messageType = MessageTextFingerprint.classDef.type
        fillMessagesStub()
        fillMessageGetterStubs(messageType)
    }
}

private fun fillMessagesStub() {
    val getter = SessionMessagesFingerprint.method
    val sessionType = ChatSessionFingerprint.originalClassDef.type
    val listType = classDefBy(getter.returnType)
    if (getter.definingClass != sessionType || "Ljava/util/List;" !in listType.interfaces ||
        "Ljava/util/RandomAccess;" !in listType.interfaces
    ) {
        throw PatchException("${descriptor(getter)} is not the displayed message list of $sessionType")
    }
    mutableClassDefBy(HOST_CHAT_CLASS).replaceStub(
        "messages",
        MESSAGES_STUB_REGISTERS,
        """
            check-cast p0, $sessionType
            invoke-virtual { p0 }, ${descriptor(getter)}
            move-result-object v0
            return-object v0
        """,
    )
}

private fun fillMessageGetterStubs(messageType: String) {
    val (_, _, roleCall, statusCall) = MessageRecordFingerprint.instructionMatches
    val chat = mutableClassDefBy(HOST_CHAT_CLASS)
    mapOf("role" to roleCall, "statusOf" to statusCall).forEach { (stub, call) ->
        val getter = call.instruction.getReference<MethodReference>()!!
        if (getter.definingClass != messageType || getter.returnType != "Ljava/lang/String;") {
            throw PatchException("${descriptor(getter)} is not a string getter of $messageType")
        }
        chat.replaceStub(
            stub,
            GETTER_STUB_REGISTERS,
            """
                check-cast p0, $messageType
                invoke-virtual { p0 }, ${descriptor(getter)}
                move-result-object v0
                return-object v0
            """,
        )
    }
}

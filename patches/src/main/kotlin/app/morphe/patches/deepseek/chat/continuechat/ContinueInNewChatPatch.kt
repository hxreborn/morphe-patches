/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.continuechat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.deepseek.chat.exportmarkdown.chatSnapshotPatch
import app.morphe.patches.deepseek.chat.newchatswipe.captureNewChatButton
import app.morphe.patches.deepseek.chat.newchatswipe.hasShape
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub

private const val CONTINUE_CHAT = "Lapp/hxreborn/extension/deepseek/chat/continuechat/"

private const val NEW_CHAT_BUTTON_CLASS = "${CONTINUE_CHAT}NewChatButton;"

private const val ATTACHED_CHAT_CLASS = "${CONTINUE_CHAT}AttachedChat;"

private const val GETTER_STUB_REGISTERS = 1

@Suppress("unused")
val continueInNewChatPatch: Patch = patch(
    name = "Continue in new chat",
    description = "Adds a Continue in new chat row to the long-press menu of a message. " +
        "Opens a new chat with the old one attached as a text file. " +
        "Long chats keep the newest messages that fit. Leaves out reasoning and attachments.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(chatSnapshotPatch, patchesSettingsPatch)

    execute {
        ShareActivityFingerprint.match()
        markPatchApplied("continueInNewChat", continueInNewChatPatch)
        mutableClassDefBy("${CONTINUE_CHAT}ContinueChatRow;")
            .replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("iconId" to "ic_new_chat_outline_24"))
        captureNewChatButton(NEW_CHAT_BUTTON_CLASS, NEW_CHAT_BUTTON_CLASS)
        observeAttachments()
    }
}

private fun observeAttachments() {
    val storeServerFile = StoreServerFileFingerprint.method
    val attachmentType = storeServerFile.definingClass
    val serverFileType = storeServerFile.parameterTypes.first().toString()
    val localUri = classDefBy(attachmentType).methods.singleOrNull { it.hasShape("Landroid/net/Uri;") }
        ?: throw PatchException("$attachmentType has no single local Uri getter")
    val statusType = ServerFileStatusFingerprint.originalClassDef.type
    val status = classDefBy(serverFileType).fields.singleOrNull { it.type == statusType }
        ?: throw PatchException("$serverFileType has no single $statusType field")
    val releaseAttachment = ReleaseAttachmentFingerprint.method
    if (releaseAttachment.parameterTypes.first().toString() != attachmentType) {
        throw PatchException("${descriptor(releaseAttachment)} does not release $attachmentType")
    }

    storeServerFile.addInstructions(
        0,
        "invoke-static { p0, p1 }, $ATTACHED_CHAT_CLASS->onServerFile(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
    releaseAttachment.addInstructions(
        0,
        "invoke-static { p1 }, $ATTACHED_CHAT_CLASS->onReleased(Ljava/lang/Object;)V",
    )
    mutableClassDefBy(ATTACHED_CHAT_CLASS).apply {
        replaceStub(
            "localUri",
            GETTER_STUB_REGISTERS,
            """
                check-cast p0, $attachmentType
                invoke-virtual { p0 }, ${descriptor(localUri)}
                move-result-object p0
                return-object p0
            """,
        )
        replaceStub(
            "status",
            GETTER_STUB_REGISTERS,
            """
                check-cast p0, $serverFileType
                iget-object p0, p0, ${descriptor(status)}
                return-object p0
            """,
        )
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.deletedmessages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.MESSAGE_ENTITY
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DELETE_SILENTLY_REGISTERS = 6
private const val SILENT_EVENT_REGISTERS = 12
private const val NOTICE_FILTER_COUNT = 3
private const val REMOVING_NOTICES = "$VIBER_SETTINGS_CLASS->removeDeletedMessageNotices()Z"
private const val STATUS_UNLESS_REMOVING = "$VIBER_SETTINGS_CLASS->hasStatusUnlessRemovingNotices(Z)Z"
private const val MIME_UNLESS_REMOVING = "$VIBER_SETTINGS_CLASS->deletedMessageMime(I)I"
private const val BODY_UNLESS_REMOVING = "$VIBER_SETTINGS_CLASS->deletedMessageBody(Ljava/lang/String;)Ljava/lang/String;"
private const val SHOW_DELETE_WITHOUT_TRACE_OPTION = "$VIBER_SETTINGS_CLASS->showDeleteWithoutTraceOption(Z)Z"

private val DELETED_MESSAGE_LONG_FIELDS = listOf("messageToken", "groupID")

private fun deletedMessageArgumentLoads(arguments: List<Pair<String, Int>>): String {
    val eventLongs = DELETED_MESSAGE_LONG_FIELDS.iterator()
    return arguments.joinToString("\n") { (type, register) ->
        when (type) {
            "J" -> "iget-wide v$register, p1, $DELETED_MESSAGE_EVENT->${eventLongs.next()}:J"
            "Ljava/lang/String;" -> "iget-object v$register, p1, $DELETED_MESSAGE_EVENT->peerPhone:Ljava/lang/String;"
            "Z" -> "const/4 v$register, 0x0"
            else -> error("Unexpected deleted message handler parameter $type")
        }
    }
}

@Suppress("unused")
val removeDeletedMessagesPatch: Patch = patch(
    name = "Remove deleted message notices",
    description = "Makes Delete for everyone leave no notice on either side and clears deleted message notices from chats. " +
        "Hides Viber's own Delete without a trace option.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("removeDeletedMessageNotices", removeDeletedMessagesPatch)
        val request = DeleteMessageRequestFingerprint.match()
        val (requestCall) = request.instructionMatches
        val requestRegisters = requestCall.instruction as RegisterRangeInstruction
        val silentFlag = requestRegisters.startRegister + requestRegisters.registerCount - 1
        request.method.addInstructions(
            requestCall.index,
            """
                invoke-static {}, $REMOVING_NOTICES
                move-result v$silentFlag
            """,
        )

        val silent = SilentDeletedMessageFingerprint.match()
        val (_, _, statusResult, _, statusBranch) = silent.instructionMatches
        val statusRegister = (statusResult.instruction as OneRegisterInstruction).registerA
        check((statusBranch.instruction as OneRegisterInstruction).registerA == statusRegister) {
            "Silent deletion status branch uses a different register"
        }
        val lookup = SilentMessageLookupFingerprint.match()
        check(lookup.originalMethod == silent.originalMethod) { "Silent deletion lookup method differs" }
        val (providerField, providerGet, lookupCall) = lookup.instructionMatches
        val messageQueryProvider = providerField.instruction.getReference<FieldReference>()!!
        val providerGetMethod = providerGet.instruction.getReference<MethodReference>()!!
        val findMessageByToken = lookupCall.instruction.getReference<MethodReference>()!!
        val deleted = DeletedMessageFingerprint.match()
        val (_, messageResult, _, messageUpdate, controllerRead) = deleted.instructionMatches
        val (_, bodyResult, mimeConstant) = deleted.instructionMatches.takeLast(NOTICE_FILTER_COUNT)
        val messageRegister = (messageResult.instruction as OneRegisterInstruction).registerA
        check((messageUpdate.instruction as FiveRegisterInstruction).registerD == messageRegister) {
            "Deleted message update uses a different entity register"
        }
        val event = DeletedMessageEventFingerprint.match()
        val (silentCall, tokenRead, groupRead, normalCall) = event.instructionMatches
        check(silentCall.instruction.getReference<MethodReference>() == silent.originalMethod) {
            "Silent event handler calls a different method"
        }
        check(normalCall.instruction.getReference<MethodReference>() == deleted.originalMethod) {
            "Normal event handler calls a different method"
        }
        val handlerArguments = deleted.originalMethod.parameterTypes.mapIndexed { index, type ->
            type.toString() to deleted.originalMethod.parameterPosition(index)
        }
        val normalCallStart = (normalCall.instruction as RegisterRangeInstruction).startRegister
        check(
            handlerArguments.filter { (type) -> type == "J" }.map { (_, register) -> normalCallStart + register } ==
                listOf(tokenRead, groupRead).map { (it.instruction as OneRegisterInstruction).registerA },
        ) {
            "Normal event handler does not pass messageToken and groupID as the first and second long arguments"
        }
        val bodyRegister = (bodyResult.instruction as OneRegisterInstruction).registerA
        val mimeRegister = (mimeConstant.instruction as OneRegisterInstruction).registerA
        val controller = silent.originalMethod.definingClass
        val controllerClass = mutableClassDefBy(controller)
        val silentDelete = descriptor(silent.originalMethod)
        val deleteSilently = "$controller->deleteMessageSilently($MESSAGE_ENTITY)V"
        controllerClass.addMethod(
            "deleteMessageSilently", listOf(MESSAGE_ENTITY), "V", AccessFlags.PUBLIC.value, DELETE_SILENTLY_REGISTERS, """
                invoke-static {}, $REMOVING_NOTICES
                move-result v0
                if-eqz v0, :done
                invoke-virtual {p1}, $MESSAGE_ENTITY->getMessageToken()J
                move-result-wide v0
                const/4 v2, 0x0
                invoke-virtual {p0, v0, v1, v2}, $silentDelete
                :done
                return-void
            """,
        )
        val handleEvent = "$controller->handleSilentDeletedMessage($DELETED_MESSAGE_EVENT)V"
        controllerClass.addMethod(
            "handleSilentDeletedMessage", listOf(DELETED_MESSAGE_EVENT), "V", AccessFlags.PUBLIC.value, SILENT_EVENT_REGISTERS, """
                invoke-static {}, $REMOVING_NOTICES
                move-result v0
                if-nez v0, :removing
                iget-wide v0, p1, $DELETED_MESSAGE_EVENT->messageToken:J
                const/4 v2, 0x0
                invoke-virtual {p0, v0, v1, v2}, $silentDelete
                return-void
                :removing
                iget-object v0, p0, ${descriptor(messageQueryProvider)}
                invoke-interface {v0}, ${descriptor(providerGetMethod)}
                move-result-object v0
                check-cast v0, ${findMessageByToken.definingClass}
                iget-wide v1, p1, $DELETED_MESSAGE_EVENT->messageToken:J
                invoke-virtual {v0, v1, v2}, ${descriptor(findMessageByToken)}
                move-result-object v0
                if-eqz v0, :missing
                iget-wide v0, p1, $DELETED_MESSAGE_EVENT->messageToken:J
                const/4 v2, 0x0
                invoke-virtual {p0, v0, v1, v2}, $silentDelete
                return-void
                :missing
                iget-object v1, p1, $DELETED_MESSAGE_EVENT->peerPhone:Ljava/lang/String;
                invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
                move-result v1
                if-nez v1, :done
                move-object v0, p0
                ${deletedMessageArgumentLoads(handlerArguments)}
                invoke-virtual/range {v0 .. v6}, ${descriptor(deleted.originalMethod)}
                :done
                return-void
            """,
        )
        val controllerRegister = (silentCall.instruction as FiveRegisterInstruction).registerC
        event.method.replaceInstruction(silentCall.index, "invoke-virtual {v$controllerRegister, p1}, $handleEvent")
        silent.method.addInstructions(
            statusResult.index + 1,
            """
                invoke-static {v$statusRegister}, $STATUS_UNLESS_REMOVING
                move-result v$statusRegister
            """,
        )
        deleted.method.addInstructions(
            mimeConstant.index + 1,
            """
                invoke-static {v$mimeRegister}, $MIME_UNLESS_REMOVING
                move-result v$mimeRegister
            """,
        )
        deleted.method.addInstructions(
            bodyResult.index + 1,
            """
                invoke-static {v$bodyRegister}, $BODY_UNLESS_REMOVING
                move-result-object v$bodyRegister
            """,
        )
        deleted.method.addInstructions(messageUpdate.index + 1, "invoke-virtual {v${(controllerRead.instruction as TwoRegisterInstruction).registerB}, v$messageRegister}, $deleteSilently")

        DeleteWithoutTraceMenuItemFingerprint.match().apply {
            val (_, removeItem) = instructionMatches
            val keepIndex = removeItem.index + 1
            method.addInstructions(
                keepIndex,
                """
                    invoke-static {}, $REMOVING_NOTICES
                    move-result t0
                    if-eqz t0, :keep
                    return-void
                """,
                ExternalLabel("keep", keepIndex),
            )
        }
        DeleteOptionsDialogConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $SHOW_DELETE_WITHOUT_TRACE_OPTION
                move-result p1
            """,
        )
    }
}

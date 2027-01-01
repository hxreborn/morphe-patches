/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.deleted

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.imoKeepDeletedMessagesExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.asSequence
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/imo/deleted/KeptDeletedMessages;"
private const val KEEP_MESSAGE = "$EXTENSION_CLASS->keep(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"
private const val APPLICATION = "Lcom/imo/android/imoim/IMO;"
private const val DELETED_LABEL = "Deleted"
private val DELETION_HANDLERS = 3..3

@Suppress("unused")
val keepDeletedMessagesPatch = patch(
    name = "Keep deleted messages",
    description = "Keeps received messages and their media when the sender deletes them for everyone " +
        "and marks them as deleted.",
) {
    dependsOn(imoKeepDeletedMessagesExtensionPatch)
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        val senderDeletions = ApplySenderDeletionFingerprint.matchAll(DELETION_HANDLERS)
        val (chatIdRead, _, messageCast, _, deleteTypeRead) = senderDeletions.first().instructionMatches

        val clockTime = ClockTimeFingerprint.match().originalMethod
        val timeLabels = messageTimeLabelFingerprint(clockTime).matchAll()
        val messageClass = messageCast.getInstruction<ReferenceInstruction>().reference as TypeReference
        val messageType = classDefBy(messageClass.type).interfaces.mapNotNull { classDefByOrNull(it) }
            .single { type -> type.methods.any { it.returnType == CHAT_IDENTITY } }

        prepareExtension(messageType, chatIdRead.fieldReference)

        val directionType = MessageDirectionFingerprint.originalMethod.definingClass
        val directionField = classDefBy(deleteTypeRead.fieldReference.definingClass).fields.single { it.type == directionType }
        senderDeletions.forEach { it.keepMessage(directionField) }

        SenderDeletionAppliedFingerprint.match().apply {
            val (_, _, keptMessageCast, _, afterRefresh) = instructionMatches
            val keptMessage = keptMessageCast.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                keptMessageCast.index + 1,
                """
                    invoke-static { v$keptMessage }, $EXTENSION_CLASS->isKept(Ljava/lang/Object;)Z
                    move-result t0
                    if-nez t0, :applied
                """,
                ExternalLabel("applied", method.getInstruction(afterRefresh.index)),
            )
        }

        timeLabels.forEach { label ->
            label.method.findInstructionIndicesReversedOrThrow(methodCall(clockTime))
                .forEach { index -> label.method.markDeletedTime(index) }
        }
    }
}

private fun Match.keepMessage(directionField: FieldReference) {
    val (_, _, messageCast, stockDeletion, deleteTypeRead) = instructionMatches
    val message = messageCast.getInstruction<OneRegisterInstruction>().registerA
    val deletion = deleteTypeRead.getInstruction<TwoRegisterInstruction>().registerB
    method.addInstructions(
        stockDeletion.index,
        """
            iget-object t0, v$deletion, ${descriptor(directionField)}
            iget-object t1, v$deletion, ${descriptor(deleteTypeRead.fieldReference)}
            invoke-static { v$message, t0, t1 }, $KEEP_MESSAGE
            move-result t0
            if-eqz t0, :delete
            return-object v$message
        """,
        ExternalLabel("delete", method.getInstruction(stockDeletion.index)),
    )
}

private fun prepareExtension(messageType: ClassDef, chatIdField: FieldReference) {
    val chatIdentityGetter = messageType.methods.single {
        it.returnType == CHAT_IDENTITY && it.parameterTypes.isEmpty()
    }
    val timestampGetter = messageType.methods.single { it.name == TIMESTAMP_GETTER }
    val applicationField = classDefBy(APPLICATION).fields.single { it.type == APPLICATION }

    mutableClassDefBy(EXTENSION_CLASS).apply {
        replaceStub(
            "context",
            1,
            """
                sget-object v0, ${descriptor(applicationField)}
                return-object v0
            """,
        )
        replaceStub(
            "chatIdOf",
            1,
            """
                check-cast p0, ${messageType.type}
                invoke-interface { p0 }, ${descriptor(chatIdentityGetter)}
                move-result-object p0
                if-eqz p0, :no_chat
                iget-object p0, p0, ${descriptor(chatIdField)}
                return-object p0
                :no_chat
                const/4 p0, 0x0
                return-object p0
            """,
        )
        replaceStub(
            "timestampOf",
            2,
            """
                check-cast p0, ${messageType.type}
                invoke-interface { p0 }, ${descriptor(timestampGetter)}
                move-result-wide v0
                return-wide v0
            """,
        )
        replaceResourceIdStubs(ResourceType.STRING, mapOf("deletedLabelId" to deletedLabelName()))
    }
}

private fun deletedLabelName(): String = document("res/values/strings.xml").use { document ->
    document.getElementsByTagName("string").asSequence()
        .firstOrNull { it.textContent == DELETED_LABEL }
        ?.attributes?.getNamedItem("name")?.nodeValue
        ?: throw PatchException("No \"$DELETED_LABEL\" string in res/values/strings.xml")
}

private fun MutableMethod.markDeletedTime(clockTimeCall: Int) {
    val message = getInstruction(clockTimeCall - 2).argumentRegister(0)
    val setText = clockTimeCall + 2
    val label = getInstruction(setText).argumentRegister(0)
    val time = getInstruction(setText).argumentRegister(1)
    replaceInstructions(
        setText,
        "invoke-static { v$label, v$time, v$message }, " +
            "$EXTENSION_CLASS->showTime(Landroid/widget/TextView;Ljava/lang/String;Ljava/lang/Object;)V",
    )
}

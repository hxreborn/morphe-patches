/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.viber.misc.keepdeleted

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.Match
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberKeepDeletedMessagesExtensionPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/viber/chats/KeptDeletedMessages;"
private const val KEEP_REGISTERS = 6
private const val LABEL_REGISTERS = 8
private const val KEEP_METHOD = "hxKeepDeletedMessage"
private const val LABEL_METHOD = "hxKeepDeletedLabel"

private fun MutableMethod.injectKeep(index: Int, lookupResult: Match.InstructionMatch, keep: String) {
    val entity = (lookupResult.instruction as OneRegisterInstruction).registerA
    val temporary = getFreeRegisterProvider(index, 1, entity).getFreeRegister4Bit()
    addInstructionsWithLabels(
        index,
        """
            move-object/from16 v$temporary, p0
            invoke-virtual {v$temporary, v$entity}, $keep
            move-result v$temporary
            if-eqz v$temporary, :original
            return-void
        """,
        ExternalLabel("original", getInstruction(index)),
    )
}

@Suppress("unused")
val keepDeletedMessagesPatch: Patch = patch(
    name = "Keep deleted messages",
    description = "Keeps incoming messages the sender deleted for everyone and marks them as deleted. " +
        "Wins over Remove deleted message notices for those messages.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(viberKeepDeletedMessagesExtensionPatch, spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("keepDeletedMessages", keepDeletedMessagesPatch)
        mutableClassDefBy(EXTENSION_CLASS).replaceResourceIdStubs(
            ResourceType.STRING,
            mapOf("deletedLabelId" to "snippet_type_deleted"),
        )

        val deletedMessage = KeepDeletedMessageFingerprint.match()
        val (_, lookupResult, _, updateCall) = deletedMessage.instructionMatches
        val silentDeletedMessage = KeepSilentDeletedMessageFingerprint.match()
        val (_, silentLookupResult, _, silentBranch) = silentDeletedMessage.instructionMatches
        val controller = mutableClassDefBy(deletedMessage.originalMethod.definingClass)
        controller.addMethod(
            KEEP_METHOD, listOf(MESSAGE_ENTITY), "Z", AccessFlags.PUBLIC.value, KEEP_REGISTERS,
            """
                invoke-virtual {p1}, $MESSAGE_ENTITY->isIncoming()Z
                move-result v0
                invoke-virtual {p1}, $MESSAGE_ENTITY->getMessageToken()J
                move-result-wide v1
                invoke-static {v0, v1, v2}, $EXTENSION_CLASS->keep(ZJ)Z
                move-result v0
                return v0
            """,
        )
        val keep = "${controller.type}->$KEEP_METHOD($MESSAGE_ENTITY)Z"

        deletedMessage.method.injectKeep(updateCall.index, lookupResult, keep)
        silentDeletedMessage.method.injectKeep(silentBranch.index + 1, silentLookupResult, keep)

        val binder = EditedLabelBinderFingerprint.match()
        val (ownerWrite, messageRead, _, labelRead, labelUpdate) = binder.instructionMatches
        val ownerField = ownerWrite.instruction.getReference<FieldReference>()!!
        val messageField = messageRead.instruction.getReference<FieldReference>()!!
        val labelField = labelRead.instruction.getReference<FieldReference>()!!
        val (_, _, tokenRead) = messageTokenFieldFingerprint(messageField.type).match().instructionMatches
        val tokenField = tokenRead.instruction.getReference<FieldReference>()!!
        val receiver = (labelRead.instruction as TwoRegisterInstruction).registerB
        val shown = (labelUpdate.instruction as FiveRegisterInstruction).registerD
        mutableClassDefBy(binder.originalMethod.definingClass).addMethod(
            LABEL_METHOD, listOf("Z"), "Z", AccessFlags.PUBLIC.value, LABEL_REGISTERS,
            """
                iget-object v0, p0, ${descriptor(ownerField)}
                check-cast v0, ${messageField.definingClass}
                iget-object v0, v0, ${descriptor(messageField)}
                iget-wide v1, v0, ${descriptor(tokenField)}
                iget-object v3, p0, ${descriptor(labelField)}
                invoke-static {v3, p1, v1, v2}, $EXTENSION_CLASS->updateLabel(Landroid/widget/TextView;ZJ)Z
                move-result v0
                return v0
            """,
        )
        binder.method.addInstructionsAtControlFlowLabel(
            labelRead.index,
            """
                invoke-virtual {v$receiver, v$shown}, ${binder.originalMethod.definingClass}->$LABEL_METHOD(Z)Z
                move-result v$shown
            """,
        )
    }
}

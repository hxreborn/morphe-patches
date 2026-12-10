/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.viber.misc.edithistory

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberKeepEditHistoryExtensionPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.keepdeleted.messageTokenFieldFingerprint
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.EDIT_INFO
import app.morphe.patches.viber.shared.MESSAGE_ENTITY
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/viber/chats/EditHistory;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/viber/settings/PatchesSettingsActivity;"
private const val MENU_SCREEN = "Lapp/hxreborn/extension/shared/patchesmenu/PatchesMenuScreen;"
private const val MENU_ICON = "context_menu_show_original"
private const val CAPTURE_REGISTERS = 10
private const val OLDER_EDIT_REGISTERS = 13
private const val ADD_ITEM_METHOD = "hxAddEditHistoryItem"
private const val SHOW_METHOD = "hxShowEditHistory"
private const val MENU_METHOD_REGISTERS = 5
private const val MESSAGE_LOOKUP_FILTER = 2
private const val FLAG_REMOVAL_FILTER = 4
private const val EDIT_TOKEN_READ_FILTER = 6
private const val TITLE_CALL_FILTER = 2
private const val MENU_READ_FILTER = 3
private const val ORDER_READ_FILTER = 5

@Suppress("unused")
val keepEditHistoryPatch: Patch = patch(
    name = "Keep edit history",
    description = "Keeps earlier versions of messages that you or other people edit and adds Edit history to " +
        "the message menu. Saves the versions on this device, outside Viber backups.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(viberKeepEditHistoryExtensionPatch, spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("keepEditHistory", keepEditHistoryPatch)
        captureEdits()
        addMenuItem()
        mutableClassDefBy(SETTINGS_ACTIVITY_CLASS).replaceStub(
            "openEditHistory",
            1,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->openSavedVersions($MENU_SCREEN)V
                return-void
            """,
        )
    }
}

private fun captureEdits() {
    val (messageInfoUnit, messageInfo, editInfo) = EditInfoReadFingerprint.instructionMatches
        .map { descriptor(it.instruction.getReference<MethodReference>()!!) }
    fun readLastEditToken(scratch: String, token: String, uneditedLabel: String) = """
        invoke-virtual {p0}, $messageInfoUnit
        move-result-object $scratch
        invoke-virtual {$scratch}, $messageInfo
        move-result-object $scratch
        invoke-virtual {$scratch}, $editInfo
        move-result-object $scratch
        if-eqz $scratch, :$uneditedLabel
        invoke-virtual {$scratch}, $EDIT_INFO->getEditedWithToken()J
        move-result-wide $token
    """
    val extension = mutableClassDefBy(EXTENSION_CLASS)
    extension.replaceStub(
        "captureBeforeEdit",
        CAPTURE_REGISTERS,
        """
            check-cast p0, $MESSAGE_ENTITY
            invoke-virtual {p0}, $MESSAGE_ENTITY->getMessageToken()J
            move-result-wide v0
            invoke-virtual {p0}, $MESSAGE_ENTITY->getBody()Ljava/lang/String;
            move-result-object v2
            invoke-virtual {p0}, $MESSAGE_ENTITY->getDescription()Ljava/lang/String;
            move-result-object v3
            invoke-virtual {p0}, $MESSAGE_ENTITY->getDate()J
            move-result-wide v4
            const-wide/16 v6, 0x0
            ${readLastEditToken("v8", "v6", "remember")}
            :remember
            invoke-static/range {v0 .. v7}, $EXTENSION_CLASS->rememberBeforeEdit(JLjava/lang/String;Ljava/lang/String;JJ)V
            return-void
        """,
    )
    extension.replaceStub(
        "captureAfterEdit",
        CAPTURE_REGISTERS,
        """
            check-cast p0, $MESSAGE_ENTITY
            check-cast p1, $MESSAGE_ENTITY
            invoke-virtual {p0}, $MESSAGE_ENTITY->getMessageToken()J
            move-result-wide v0
            invoke-virtual {p0}, $MESSAGE_ENTITY->getBody()Ljava/lang/String;
            move-result-object v2
            invoke-virtual {p0}, $MESSAGE_ENTITY->getDescription()Ljava/lang/String;
            move-result-object v3
            invoke-virtual {p1}, $MESSAGE_ENTITY->getMessageToken()J
            move-result-wide v4
            invoke-virtual {p1}, $MESSAGE_ENTITY->getDate()J
            move-result-wide v6
            invoke-static/range {v0 .. v7}, $EXTENSION_CLASS->recordEdit(JLjava/lang/String;Ljava/lang/String;JJ)V
            return-void
        """,
    )
    extension.replaceStub(
        "captureOlderEdit",
        OLDER_EDIT_REGISTERS,
        """
            if-eqz p0, :done
            check-cast p0, $MESSAGE_ENTITY
            check-cast p1, $MESSAGE_ENTITY
            ${readLastEditToken("v9", "v2", "done")}
            invoke-virtual {p0}, $MESSAGE_ENTITY->getMessageToken()J
            move-result-wide v0
            invoke-virtual {p1}, $MESSAGE_ENTITY->getMessageToken()J
            move-result-wide v4
            invoke-virtual {p1}, $MESSAGE_ENTITY->getBody()Ljava/lang/String;
            move-result-object v6
            invoke-virtual {p1}, $MESSAGE_ENTITY->getDate()J
            move-result-wide v7
            invoke-virtual {p0}, $MESSAGE_ENTITY->getMemberId()Ljava/lang/String;
            move-result-object v9
            invoke-virtual {p1}, $MESSAGE_ENTITY->getMemberId()Ljava/lang/String;
            move-result-object v10
            invoke-static/range {v0 .. v10}, $EXTENSION_CLASS->recordOlderEdit(JJJLjava/lang/String;JLjava/lang/String;Ljava/lang/String;)V
            :done
            return-void
        """,
    )

    EditApplyFingerprint.matchAll(1..2).forEach { match ->
        val matches = match.instructionMatches
        val editCheck = matches.first()
        val messageLookup = matches[MESSAGE_LOOKUP_FILTER]
        val flagRemoval = matches[FLAG_REMOVAL_FILTER]
        val editTokenRead = matches[EDIT_TOKEN_READ_FILTER]
        val editTokenWrite = matches.last()
        val message = (flagRemoval.instruction as FiveRegisterInstruction).registerC
        val edit = (editTokenRead.instruction as FiveRegisterInstruction).registerC
        val editToken = match.method.getInstruction<OneRegisterInstruction>(editTokenRead.index + 1).registerA
        val foundMessage = match.method.getInstruction<OneRegisterInstruction>(messageLookup.index + 1).registerA
        val checkedEdit = (editCheck.instruction as FiveRegisterInstruction).registerC
        if (foundMessage != message || checkedEdit != edit) {
            throw PatchException(
                "Message or edit register changes after the message lookup in ${descriptor(match.originalMethod)}",
            )
        }
        if (message == edit || setOf(message, edit).any { it == editToken || it == editToken + 1 }) {
            throw PatchException(
                "Message, edit and edit token registers overlap in ${descriptor(match.originalMethod)}",
            )
        }
        match.method.addInstructions(
            editTokenWrite.index + 1,
            """
                move-object/from16 t0, v$message
                move-object/from16 t1, v$edit
                invoke-static {t0, t1}, $EXTENSION_CLASS->captureAfterEdit(Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
        match.method.addInstructionsAtControlFlowLabel(
            flagRemoval.index,
            "invoke-static/range {v$message .. v$message}, $EXTENSION_CLASS->captureBeforeEdit(Ljava/lang/Object;)V",
        )
        match.method.addInstructions(
            messageLookup.index + 2,
            """
                move-object/from16 t0, v$message
                move-object/from16 t1, v$edit
                invoke-static {t0, t1}, $EXTENSION_CLASS->captureOlderEdit(Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
    }
}

private fun addMenuItem() {
    val menu = MessageMenuFingerprint.match()
    val registrationMethod = menu.instructionMatches.last().instruction.getReference<MethodReference>()!!
    val item = MessageInfoMenuItemFingerprint.instructionMatches
    val titleCall = item[TITLE_CALL_FILTER].instruction.getReference<MethodReference>()!!
    val menuField = item[MENU_READ_FILTER].instruction.getReference<FieldReference>()!!
    val orderField = item[ORDER_READ_FILTER].instruction.getReference<FieldReference>()!!
    val addCall = item.last().instruction
    val tokenField = messageTokenFieldFingerprint().instructionMatches.last()
        .instruction.getReference<FieldReference>()!!
    val menuClass = menu.classDef
    val messageField = menuClass.fields.single { it.type == tokenField.definingClass }
    val activityField = classDefBy(menuClass.superclass!!).fields.single { it.type == ACTIVITY }

    menuClass.addMethod(
        ADD_ITEM_METHOD, listOf("I"), "V", AccessFlags.PUBLIC.value, MENU_METHOD_REGISTERS,
        """
            iget-object v2, p0, ${descriptor(messageField)}
            iget-wide v0, v2, ${descriptor(tokenField)}
            invoke-static {v0, v1}, $EXTENSION_CLASS->hasHistory(J)Z
            move-result v0
            if-eqz v0, :done
            const v0, ${resourceId(ResourceType.STRING, MESSAGE_INFO_TITLE)}
            const v1, ${resourceId(ResourceType.DRAWABLE, MENU_ICON)}
            invoke-virtual {p0, v0, v1}, ${descriptor(titleCall)}
            move-result-object v1
            iget-object v2, p0, ${descriptor(activityField)}
            invoke-static {v2, v0, v1}, $EXTENSION_CLASS->menuTitle(Landroid/content/Context;ILjava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object v0
            iget-object v1, p0, ${descriptor(menuField)}
            invoke-static {}, $EXTENSION_CLASS->menuItemId()I
            move-result v2
            ${addCall.opcode.name} {v1, v2, p1, v0}, ${descriptor(addCall.getReference<MethodReference>()!!)}
            :done
            return-void
        """,
    )
    menuClass.addMethod(
        SHOW_METHOD, listOf("I"), "Z", AccessFlags.PUBLIC.value, MENU_METHOD_REGISTERS,
        """
            invoke-static {}, $EXTENSION_CLASS->menuItemId()I
            move-result v0
            if-eq p1, v0, :show
            const/4 v0, 0x0
            return v0
            :show
            iget-object v0, p0, ${descriptor(messageField)}
            iget-wide v1, v0, ${descriptor(tokenField)}
            iget-object v0, p0, ${descriptor(activityField)}
            invoke-static {v0, v1, v2}, $EXTENSION_CLASS->showHistory(${ACTIVITY}J)V
            const/4 v0, 0x1
            return v0
        """,
    )

    val itemType = MessageInfoMenuItemFingerprint.classDef.type
    val itemRegistrations = menu.method.findInstructionIndicesReversedOrThrow {
        opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>() == registrationMethod
    }.filter { index ->
        val listener = menu.method.getInstruction<FiveRegisterInstruction>(index).registerE
        val listenerCreation = menu.method.indexOfFirstInstructionReversed(index) {
            opcode == Opcode.NEW_INSTANCE && (this as OneRegisterInstruction).registerA == listener
        }
        listenerCreation >= 0 &&
            menu.method.getInstruction<Instruction>(listenerCreation).getReference<TypeReference>()?.type == itemType
    }
    if (itemRegistrations.isEmpty()) throw PatchException("No Message info registration in ${menuClass.type}")
    itemRegistrations.forEach { index ->
        val registrationCall = menu.method.getInstruction<FiveRegisterInstruction>(index)
        menu.method.addInstructions(
            index + 1,
            """
                move-object/from16 t0, v${registrationCall.registerE}
                iget t0, t0, ${descriptor(orderField)}
                move-object/from16 t1, v${registrationCall.registerC}
                invoke-virtual {t1, t0}, ${menuClass.type}->$ADD_ITEM_METHOD(I)V
            """,
        )
    }
    MessageMenuClickFingerprint.method.addInstructions(
        0,
        """
            invoke-virtual/range {p0 .. p1}, ${menuClass.type}->$SHOW_METHOD(I)Z
            move-result t0
            if-eqz t0, :host_click
            return t0
        """,
        ExternalLabel("host_click", 0),
    )
}

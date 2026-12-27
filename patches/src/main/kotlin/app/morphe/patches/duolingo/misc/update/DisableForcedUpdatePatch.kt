/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.update

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegisterNumber
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val UPDATE_MESSAGE_METHOD = "hxrebornUpdateMessage"
private const val UPDATE_MESSAGE_METHOD_REGISTERS = 7
private const val EVERY_FIELD_PRESENT_MASK = 0x7
private const val REMINDER_FREQUENCY_SECONDS = 86_400

private fun updateMessageConstructor(): MethodReference {
    val (_, minApiLevelRead, _, targetVersionRead, frequencyRead) = UpdateReminderDecisionFingerprint.instructionMatches
    val expectedFields = listOf(frequencyRead, minApiLevelRead, targetVersionRead)
        .map { it.fieldReference }

    val constructor = UpdateMessageConstructorFingerprint.originalMethod
    val writtenFields = constructor.parameterTypes.indices.drop(1).map { parameter ->
        val register = constructor.parameterRegisterNumber(parameter)
        constructor.instructions.firstOrNull {
            it.opcode == Opcode.IPUT && (it as TwoRegisterInstruction).registerA == register
        }?.getReference<FieldReference>()
    }
    if (writtenFields != expectedFields) {
        throw PatchException("Update message constructor writes $writtenFields, expected $expectedFields")
    }
    return constructor
}

@Suppress("unused")
val disableForcedUpdatePatch: Patch = patch(
    name = "Disable forced update",
    description = "Replaces the screen that blocks an outdated app with a daily reminder. " +
        "Features Duolingo drops for old versions can still fail.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("disableForcedUpdate", disableForcedUpdatePatch)

        val constructor = updateMessageConstructor()
        val (minimumVersionRead, _, _, installedVersionLoad, _) = UpdateWallCheckFingerprint.instructionMatches
        val (_, _, messageRead) = UpdateMessageSourceFingerprint.instructionMatches
        val minimumVersion = minimumVersionRead.fieldReference
        val message = messageRead.fieldReference
        val installedVersion = installedVersionLoad.getInstruction<NarrowLiteralInstruction>().narrowLiteral

        val updateMessage = mutableClassDefBy(UPDATE_WALL_CLASS).addMethod(
            UPDATE_MESSAGE_METHOD,
            emptyList(),
            UPDATE_MESSAGE_CLASS,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            UPDATE_MESSAGE_METHOD_REGISTERS,
            """
                iget-object v0, p0, ${descriptor(message)}
                iget-object v1, p0, ${descriptor(minimumVersion)}
                const v2, $installedVersion
                invoke-static { v1, v2 }, $PATCH_SETTINGS_CLASS->requiredVersion(Ljava/lang/Integer;I)I
                move-result v5
                if-eqz v5, :original
                new-instance v0, $UPDATE_MESSAGE_CLASS
                const v2, $EVERY_FIELD_PRESENT_MASK
                const v3, $REMINDER_FREQUENCY_SECONDS
                const/4 v4, 0x0
                invoke-direct { v0, v2, v3, v4, v5 }, ${descriptor(constructor)}
                :original
                return-object v0
            """,
        )

        val minimumVersionRegister = minimumVersionRead.getInstruction<TwoRegisterInstruction>().registerA
        UpdateWallCheckFingerprint.method.addInstructions(
            minimumVersionRead.index + 1,
            """
                invoke-static { v$minimumVersionRegister }, $PATCH_SETTINGS_CLASS->minimumVersionOrNull(Ljava/lang/Integer;)Ljava/lang/Integer;
                move-result-object v$minimumVersionRegister
            """,
        )

        val messageRegisters = messageRead.getInstruction<TwoRegisterInstruction>()
        UpdateMessageSourceFingerprint.method.apply {
            replaceInstruction(
                messageRead.index,
                "invoke-virtual { v${messageRegisters.registerB} }, ${descriptor(updateMessage)}",
            )
            addInstruction(messageRead.index + 1, "move-result-object v${messageRegisters.registerA}")
        }

        val (reminderTextLoad, setReminderText) = UpdateReminderDialogFingerprint.instructionMatches
        val (forcedUpdateTextLoad, _) = ForcedUpdateDialogFingerprint.instructionMatches
        val reminderTextRegister = reminderTextLoad.getInstruction<OneRegisterInstruction>().registerA
        val forcedUpdateText = forcedUpdateTextLoad.getInstruction<NarrowLiteralInstruction>().narrowLiteral
        UpdateReminderDialogFingerprint.method.addInstructions(
            setReminderText.index,
            """
                const t0, $forcedUpdateText
                invoke-static { v$reminderTextRegister, t0 }, $PATCH_SETTINGS_CLASS->updateReminderMessage(II)I
                move-result v$reminderTextRegister
            """,
        )
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.chatbackup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberChatBackupToFileExtensionPatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACTIVITY = "Landroid/app/Activity;"
private const val URI = "Landroid/net/Uri;"

@Suppress("unused")
val chatBackupToFilePatch: Patch = patch(
    name = "Chat backup to file",
    description = "Adds Back up chats and Restore chats to the patches menu. Saves messages to a file you choose " +
        "and reads them back, without Google Drive.",
    default = false,
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(viberChatBackupToFileExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("chatBackupToFile", chatBackupToFilePatch)

        val start = BackupProcessStartFingerprint.method
        val manager = start.definingClass
        val startCall = "$manager->${start.name}(${start.parameterTypes.single()})Z"
        val backupParams = LocalBackupParamsFingerprint.classDef.type
        val restoreParams = LocalRestoreParamsFingerprint.classDef.type

        BackupProcessManagerConstructorFingerprint.method.apply {
            val superCall = indexOfFirstInstructionOrThrow {
                opcode == Opcode.INVOKE_DIRECT && getReference<MethodReference>()?.name == "<init>"
            }
            val managerRegister = getInstruction<FiveRegisterInstruction>(superCall).registerC
            addInstructions(
                superCall + 1,
                "invoke-static { v$managerRegister }, $CHAT_BACKUP_CLASS->setBackupManager(Ljava/lang/Object;)V",
            )
        }

        val hostCopy = LocalBackupCopyFingerprint.method
        hostCopy.addInstructions(
            0,
            """
                invoke-static { p1 }, $CHAT_BACKUP_CLASS->copyToChosenFile($URI)Z
                move-result t0
                if-eqz t0, :host_copy
                sget-object t0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object t0
            """,
            ExternalLabel("host_copy", hostCopy.instructions.first()),
        )

        StartBackupStubFingerprint.method.addInstructions(
            0,
            """
                check-cast p0, $manager
                new-instance t0, $backupParams
                invoke-direct { t0 }, $backupParams-><init>()V
                invoke-virtual { p0, t0 }, $startCall
                move-result t0
                return t0
            """,
        )
        StartRestoreStubFingerprint.method.addInstructions(
            0,
            """
                check-cast p0, $manager
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object t0
                new-instance t1, $restoreParams
                invoke-direct { t1, p1, t0 }, $restoreParams-><init>(${URI}Ljava/util/List;)V
                invoke-virtual { p0, t1 }, $startCall
                move-result t0
                return t0
            """,
        )
        BackUpChatsStubFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $CHAT_BACKUP_CLASS->backUp($ACTIVITY)V
                return-void
            """,
        )
        RestoreChatsStubFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $CHAT_BACKUP_CLASS->restore($ACTIVITY)V
                return-void
            """,
        )
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.chatbackup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.viberChatBackupToFileExtensionPatch
import app.morphe.patches.viber.misc.settings.ApplicationContextFingerprint
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACTIVITY = "Landroid/app/Activity;"
private const val URI = "Landroid/net/Uri;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"
private const val FOLDER_USAGE = "Lapp/hxreborn/extension/viber/chatbackup/BackupFolderUsage;"

@Suppress("unused")
val chatBackupToFilePatch: Patch = patch(
    name = "Chat backup to file",
    description = "Adds a Chat backups screen to the patches menu. Back up chats saves messages to a file you " +
        "choose and Restore chats reads them back, without Google Drive. Scheduled backups save to a folder on a " +
        "timer while Viber is open.",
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

        start.addInstruction(0, "invoke-static { }, $CHAT_BACKUP_CLASS->clearCopyFailure()V")

        val showMessage = BackupCompleteMessageFingerprint.matchAll()
            .map { it.instructionMatches.last().methodReference }
            .distinct()
            .single()
        showMessage.getMutableMethod().addInstructions(
            0,
            """
                const t0, ${resourceId(ResourceType.STRING, BACKUP_COMPLETE_MESSAGE)}
                const t1, ${resourceId(ResourceType.STRING, BACKUP_ERROR_MESSAGE)}
                invoke-static { p2, t0, t1 }, $CHAT_BACKUP_CLASS->shownMessageId(III)I
                move-result p2
            """,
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
        ChooseBackupFolderStubFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $CHAT_BACKUP_CLASS->chooseFolder($ACTIVITY$RUNNABLE)V
                return-void
            """,
        )
        BackupFolderUsageStubFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $CHAT_BACKUP_CLASS->folderUsage($CONTEXT$STRING)$FOLDER_USAGE
                move-result-object t0
                return-object t0
            """,
        )
        ApplicationContextFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $AUTO_BACKUP_CLASS->register(Landroid/app/Application;)V",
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

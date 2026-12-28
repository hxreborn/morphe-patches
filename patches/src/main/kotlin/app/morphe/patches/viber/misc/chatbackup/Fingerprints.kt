/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.chatbackup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val CHAT_BACKUP_CLASS = "Lapp/hxreborn/extension/viber/chatbackup/ChatBackup;"

internal const val AUTO_BACKUP_CLASS = "Lapp/hxreborn/extension/viber/chatbackup/AutoBackup;"

internal const val BACKUP_COMPLETE_MESSAGE = "backup_export_complete"

internal const val BACKUP_ERROR_MESSAGE = "dialog_437_title"

private const val SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/viber/settings/PatchesSettingsActivity;"

internal object StartBackupStubFingerprint : Fingerprint(
    definingClass = CHAT_BACKUP_CLASS,
    name = "startBackup",
)

internal object StartRestoreStubFingerprint : Fingerprint(
    definingClass = CHAT_BACKUP_CLASS,
    name = "startRestore",
)

internal object BackUpChatsStubFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_CLASS,
    name = "backUpChats",
)

internal object ChooseBackupFolderStubFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_CLASS,
    name = "chooseBackupFolder",
)

internal object BackupFolderUsageStubFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_CLASS,
    name = "backupFolderUsage",
)

internal object RestoreChatsStubFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY_CLASS,
    name = "restoreChats",
)

internal object BackupProcessStartFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(string("Restoring from secondary is not supported")),
)

internal object BackupProcessManagerConstructorFingerprint : Fingerprint(
    classFingerprint = BackupProcessStartFingerprint,
    name = "<init>",
)

internal object LocalBackupParamsFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("BackupLocallyParams()")),
)

internal object LocalRestoreParamsFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(string("RestoreLocallyParams(fromFileUri=")),
)

internal object LocalBackupCopyFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/net/Uri;", "L", "L"),
    filters = listOf(string("Messages copied to logs dir")),
)

internal object BackupCompleteMessageFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, BACKUP_COMPLETE_MESSAGE),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = listOf("Landroid/content/Context;", "I"),
            returnType = "V",
        ),
    ),
)

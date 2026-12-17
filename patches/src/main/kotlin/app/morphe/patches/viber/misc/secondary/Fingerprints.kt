/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.secondary

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object SecondaryModeDefaultFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        methodCall(returnType = "Z", parameters = listOf(), opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        string("use_as_secondary"),
    ),
)

internal object SetSecondaryModeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(string("Secondary state was changed to ")),
)

internal fun secondaryModeResetFingerprint(tabletCheck: MethodReference, setSecondaryMode: MethodReference) =
    Fingerprint(
        filters = listOf(
            methodCall(tabletCheck),
            opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
            methodCall(setSecondaryMode, MatchAfterImmediately()),
        ),
    )

internal object SecondaryPlatformNameFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    isStatic = true,
    filters = listOf(
        methodCall(returnType = "Z", parameters = emptyList(), opcode = Opcode.INVOKE_STATIC),
        string("AndroidTablet"),
        string("Android"),
    ),
)

internal object RegistrationDeviceTypeFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.BOOL, "send_tablet_device_type_on_registration"),
        methodCall(
            definingClass = "Landroid/content/res/Resources;",
            name = "getBoolean",
            parameters = listOf("I"),
            returnType = "Z",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object BackupMetadataFingerprint : Fingerprint(
    returnType = "Lcom/viber/voip/backup/BackupInfo;",
    filters = listOf(string("backupMetadataVersion")),
)

internal fun secondaryBackupAvailabilityFingerprint(secondaryMode: MethodReference) = Fingerprint(
    classFingerprint = BackupMetadataFingerprint,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(secondaryMode),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal fun backupAccountPermissionsFingerprint(backupMetadataClass: String) = Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/app/Activity;", "Landroidx/fragment/app/Fragment;", "L", "L"),
    filters = listOf(
        fieldAccess(definingClass = backupMetadataClass, type = "I", opcode = Opcode.SGET),
        fieldAccess(type = "[Ljava/lang/String;", opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object BackupFragmentFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("getViewBinding()Lcom/viber/voip/databinding/FragmentBackupBinding;")),
)

internal object BackupAccountPermissionRequestFingerprint : Fingerprint(
    classFingerprint = BackupFragmentFingerprint,
    parameters = listOf("I"),
    returnType = "V",
    filters = listOf(
        string("accountPermissionsHelper"),
        methodCall(parameters = emptyList(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal fun backupAccountPermissionHelperFingerprint(helperClass: String) = Fingerprint(
    definingClass = helperClass,
    name = "<init>",
    filters = listOf(fieldAccess(type = "[Ljava/lang/String;", opcode = Opcode.IPUT_OBJECT)),
)

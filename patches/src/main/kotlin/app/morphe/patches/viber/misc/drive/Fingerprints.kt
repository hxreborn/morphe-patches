/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.drive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun driveErrorDialogFingerprint(dialogCode: String, messageResource: String) = Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, messageResource),
        methodCall(parameters = listOf("I"), returnType = "V", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lcom/viber/voip/ui/dialogs/DialogCode;", name = dialogCode),
    ),
)

internal fun dialogMessageResourceSetterFingerprint(messageSetter: MethodReference) = Fingerprint(
    definingClass = messageSetter.definingClass,
    name = messageSetter.name,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(fieldAccess(opcode = Opcode.IPUT_OBJECT, type = "Ljava/lang/CharSequence;")),
)

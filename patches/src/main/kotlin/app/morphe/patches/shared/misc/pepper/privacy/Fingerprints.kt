/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val HARDWARE_ID_HEADER = "Pepper-Hardware-Id"

private const val STRING = "Ljava/lang/String;"
private const val FIELD_READ_WINDOW = 2
private const val HEADER_WINDOW = 12

internal object PepperApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/pepper/apps/android/app/PepperApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

internal object HardwareIdInterceptorFingerprint : Fingerprint(
    name = "intercept",
    filters = listOf(
        fieldAccess(type = STRING, opcode = Opcode.IGET_OBJECT),
        string(HARDWARE_ID_HEADER, location = MatchAfterWithin(HEADER_WINDOW)),
        methodCall(
            parameters = listOf(STRING, STRING),
            opcode = Opcode.INVOKE_VIRTUAL,
            location = MatchAfterWithin(FIELD_READ_WINDOW),
        ),
    ),
)

internal object ReadDeviceDataFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("ReadDeviceData(hardwareId="),
        fieldAccess(type = STRING, opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(FIELD_READ_WINDOW)),
    ),
)

internal object AppStartProcessRequiredStepsFingerprint : Fingerprint(
    name = "toString",
    strings = listOf(", shouldShowAndroidNotificationPermissionScreen="),
    filters = listOf(
        string("AppStartProcessRequiredSteps(shouldShowConsentManagementPlatform="),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, location = MatchAfterWithin(FIELD_READ_WINDOW)),
    ),
)

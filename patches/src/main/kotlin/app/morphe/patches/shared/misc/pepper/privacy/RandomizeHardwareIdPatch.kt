/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.pepperPrivacyExtensionPatch
import app.morphe.patches.shared.misc.pepper.constructorStoring
import app.morphe.patches.shared.misc.pepper.field
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterPosition
import app.morphe.patches.shared.misc.smali.parameterRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val HARDWARE_ID_EXTENSION = "Lapp/hxreborn/extension/pepper/privacy/HardwareId;"

@Suppress("unused")
val randomizeHardwareIdPatch: Patch = patch(
    name = "Randomize hardware ID",
    description = "Replaces the device-derived Pepper ID with one random ID per app installation.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, pepperPrivacyExtensionPatch)

    execute {
        PepperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $HARDWARE_ID_EXTENSION->initialize(Landroid/content/Context;)V",
        )
        randomizeRegisteredHardwareId()
        randomizeHeaderHardwareId()
        markPatchApplied("randomizeHardwareId", randomizeHardwareIdPatch)
    }
}

private fun randomizeRegisteredHardwareId() {
    val readDeviceData = ReadDeviceDataFingerprint.match()
    val (_, printedHardwareId) = readDeviceData.instructionMatches
    val hardwareIdField = printedHardwareId.instruction.field
    if (hardwareIdField.definingClass != readDeviceData.classDef.type) {
        throw PatchException(
            "ReadDeviceData prints ${descriptor(hardwareIdField)} after hardwareId=, " +
                "which is not a field of ${readDeviceData.classDef.type}",
        )
    }

    val store = readDeviceData.classDef.constructorStoring(hardwareIdField, Opcode.IPUT_OBJECT)
    val constructor = store.constructor
    val firstParameterRegister = constructor.p0Register + constructor.parameterPosition(0)
    if (store.sourceRegister != firstParameterRegister) {
        throw PatchException(
            "ReadDeviceData stores v${store.sourceRegister} in ${descriptor(hardwareIdField)}, " +
                "expected the first parameter in v$firstParameterRegister",
        )
    }

    constructor.addInstructions(
        store.index,
        """
            invoke-static { }, $HARDWARE_ID_EXTENSION->getOrCreate()Ljava/lang/String;
            move-result-object ${constructor.parameterRegister(0)}
        """,
    )
}

private fun randomizeHeaderHardwareId() {
    val interceptor = HardwareIdInterceptorFingerprint.match()
    val (hardwareIdLoad, headerName, addHeader) = interceptor.instructionMatches
    val hardwareIdField = hardwareIdLoad.instruction.field
    if (hardwareIdField.definingClass != interceptor.classDef.type) {
        throw PatchException(
            "$HARDWARE_ID_HEADER is read from ${descriptor(hardwareIdField)}, " +
                "which is not a field of the interceptor ${interceptor.classDef.type}",
        )
    }
    val hardwareIdRegister = (hardwareIdLoad.instruction as TwoRegisterInstruction).registerA
    val headerCall = addHeader.instruction as FiveRegisterInstruction
    val headerNameRegister = (headerName.instruction as OneRegisterInstruction).registerA
    if (headerCall.registerD != headerNameRegister) {
        throw PatchException(
            "$HARDWARE_ID_HEADER is in v$headerNameRegister but the header call names v${headerCall.registerD}",
        )
    }
    if (headerCall.registerE != hardwareIdRegister) {
        throw PatchException(
            "$HARDWARE_ID_HEADER value is v${headerCall.registerE}, " +
                "expected the register loaded from ${descriptor(hardwareIdField)}, v$hardwareIdRegister",
        )
    }

    interceptor.method.addInstructions(
        hardwareIdLoad.index + 1,
        """
            invoke-static { }, $HARDWARE_ID_EXTENSION->getOrCreate()Ljava/lang/String;
            move-result-object v$hardwareIdRegister
        """,
    )
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castle.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.secshell.SecShellPayload
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val DEVICE_GUID_CLASS = "Lapp/hxreborn/extension/castle/device/DeviceGuid;"

private const val NATIVE_KEYS_CLASS = "Lcom/liwf/basedqso/DqNativeSignUtil;"
private const val MMKV_CLASS = "Lcom/tencent/mmkv/MMKV;"

internal fun MutableMethod.useRegisteredGuid() {
    val storeIndex = indexOfFirstInstructionOrThrow(fieldAccess(type = MMKV_CLASS, opcode = Opcode.IGET_OBJECT))
    val storeField = getInstruction(storeIndex).getReference<FieldReference>()!!
    val (index, loadStore, store) = if (storeField.definingClass == definingClass) {
        Triple(0, "iget-object v0, p0, $storeField", "v0")
    } else {
        Triple(storeIndex + 1, "", "v${getInstruction<TwoRegisterInstruction>(storeIndex).registerA}")
    }

    addInstructions(
        index,
        """
            $loadStore
            invoke-static { $store }, $DEVICE_GUID_CLASS->registeredGuid(Landroid/content/SharedPreferences;)Ljava/lang/String;
            move-result-object t0
            if-eqz t0, :host_guid
            return-object t0
            :host_guid
            nop
        """,
    )
}

internal fun MutableMethod.observeResponseKey() {
    val ivCreation = indexOfFirstInstructionOrThrow(
        methodCall(definingClass = "Ljavax/crypto/spec/IvParameterSpec;", name = "<init>", parameters = listOf("[B")),
    )
    val key = getInstruction<FiveRegisterInstruction>(ivCreation).registerD
    addInstruction(ivCreation, "invoke-static { v$key }, $DEVICE_GUID_CLASS->observeResponseKey([B)V")
}

internal fun retryCheck(responseRegister: Int, clientType: Int, nativeKeys: FieldReference) = """
    sget-object t0, $nativeKeys
    invoke-virtual { t0 }, $NATIVE_KEYS_CLASS->signParamKeyFromJNI()Ljava/lang/String;
    move-result-object t0
    const-string t1, "$clientType"
    invoke-static { v$responseRegister, t1, t0 }, $DEVICE_GUID_CLASS->shouldRetry(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Z
    move-result t0
"""

internal fun nativeKeysField(): FieldReference =
    classDefBy(NATIVE_KEYS_CLASS).staticFields.single { it.type == NATIVE_KEYS_CLASS }

internal fun SecShellPayload.nativeKeysField() =
    method(NATIVE_KEYS_CLASS, "<clinit>").instructions.firstNotNullOf { it.getReference<FieldReference>() }

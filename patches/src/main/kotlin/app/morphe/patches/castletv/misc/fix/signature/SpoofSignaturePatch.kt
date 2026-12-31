/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.castletv.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.castle.shared.DEVICE_GUID_CLASS
import app.morphe.patches.castle.shared.nativeKeysField
import app.morphe.patches.castle.shared.observeResponseKey
import app.morphe.patches.castle.shared.retryCheck
import app.morphe.patches.castle.shared.useRegisteredGuid
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.PackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.castleDeviceGuidExtensionPatch

private const val TV_CLIENT_TYPE = 6

private class SwitchCase(val key: Int, val range: IntRange)

private fun MutableMethod.switchCaseStartIndices(): Map<Int, Int> {
    val instructions = instructions.toList()
    val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val switchIndex = instructions.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    if (switchIndex < 0) throw PatchException("No packed-switch in $definingClass->$name")
    val switchAddress = addresses[switchIndex]
    val payloadAddress = switchAddress + (instructions[switchIndex] as OffsetInstruction).codeOffset
    val payload = instructions.getOrNull(addresses.indexOf(payloadAddress)) as? PackedSwitchPayload
        ?: throw PatchException("No packed-switch payload in $definingClass->$name")
    return payload.switchElements.associate { element ->
        val start = addresses.indexOf(switchAddress + element.offset)
        if (start < 0) throw PatchException("Switch case ${element.key} has no target in $definingClass->$name")
        element.key to start
    }
}

private fun MutableMethod.signerSwitchCase(): SwitchCase? {
    if (instructions.none { it.opcode == Opcode.PACKED_SWITCH }) return null
    val signingLogIndex = indexOfFirstStringInstructionOrThrow(REQUEST_SIGNING_LOG)
    val caseStarts = switchCaseStartIndices()
    val (signerKey, signerStart) = caseStarts.entries.filter { it.value <= signingLogIndex }.maxByOrNull { it.value }
        ?: throw PatchException("No switch case of $definingClass->$name contains \"$REQUEST_SIGNING_LOG\"")
    val signerEnd = caseStarts.values.filter { it > signerStart }.minOrNull() ?: instructions.size
    return SwitchCase(signerKey, signerStart until signerEnd)
}

private fun observeDecryptedResponses() {
    ResponseBodyCreationFingerprint.match().apply {
        val (_, _, createResponseBody) = instructionMatches
        val json = createResponseBody.getInstruction<FiveRegisterInstruction>().registerC
        method.addInstruction(
            createResponseBody.index,
            "invoke-static { v$json }, $DEVICE_GUID_CLASS->observeResponse($STRING_CLASS)V",
        )
        method.observeResponseKey()
    }
}

private fun MutableMethod.addSignedRequestRetry(nativeKeys: FieldReference) {
    val signerCase = signerSwitchCase()
    val signerRange = signerCase?.range ?: instructions.indices
    val constructSigner = signerCase?.let {
        """
            const t1, ${it.key}
            invoke-direct { t0, t1 }, $definingClass-><init>(I)V
        """
    } ?: "invoke-direct { t0 }, $definingClass-><init>()V"
    val chainType = parameterTypes.single().toString()

    val proceedCalls = findInstructionIndicesReversed {
        getReference<MethodReference>()?.let {
            it.definingClass != definingClass && it.parameterTypes.size == 1 && it.returnType == returnType
        } == true
    }.filter { it in signerRange }
    if (proceedCalls.isEmpty()) throw PatchException("No proceed call in the request signer $definingClass->$name")

    proceedCalls.forEach { index ->
        val call = getInstruction<FiveRegisterInstruction>(index)
        if (getInstruction(index + 1).opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Proceed call at $index in $definingClass->$name has no move-result-object")
        }
        val response = getInstruction<OneRegisterInstruction>(index + 1).registerA
        val savedChain = findFreeRegister(index, response, call.registerC, call.registerD)
        addInstructions(
            index + 2,
            """
                ${retryCheck(response, TV_CLIENT_TYPE, nativeKeys)}
                if-eqz t0, :signed_once_$index
                invoke-interface { v$response }, Ljava/io/Closeable;->close()V
                new-instance t0, $definingClass
                $constructSigner
                invoke-virtual { t0, v$savedChain }, $definingClass->$name($chainType)$returnType
                move-result-object v$response
                :signed_once_$index
                nop
            """,
        )
        addInstruction(index, "move-object/from16 v$savedChain, v${call.registerC}")
    }
}

@Suppress("unused")
val spoofSignaturePatch = patch(
    name = "Spoof signature",
    description = "Removes the modified app warning that stops video playback.",
) {
    dependsOn(castleDeviceGuidExtensionPatch)
    compatibleWith(AppCompatibilities.CASTLE_FOR_TV)
    execute {
        val certificate = packageMetadata.stockSigningCertificate().encoded.toHexString()

        SignatureDigestFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, $SIGNATURE_CLASS
                const-string v1, "$certificate"
                invoke-direct { v0, v1 }, $SIGNATURE_CLASS-><init>($STRING_CLASS)V
                move-object p0, v0
            """,
        )

        listOf(RepositoryGuidFingerprint, ApplicationGuidFingerprint).forEach {
            it.method.useRegisteredGuid()
        }

        IsDeviceFlaggedFingerprint.method.returnBoxedBooleanEarly(false)

        observeDecryptedResponses()
        RequestSigningFingerprint.method.addSignedRequestRetry(nativeKeysField())
    }
}

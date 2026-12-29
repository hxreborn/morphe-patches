/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.connection

import app.morphe.patcher.Match.InstructionMatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.extension.protonVpnConnectionExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val VPN_CONNECTION = "Lapp/hxreborn/extension/protonvpn/connection/VpnConnection;"
internal const val VPN_STATE = "Lcom/protonvpn/android/vpn/VpnState\$"
private const val CONNECT_WITHOUT_DELEGATE_PARAMETERS = 2

private fun backgroundDelegateRead(method: MutableMethod, call: InstructionMatch, managerType: String): String? {
    if (call.methodReference.parameterTypes.size == CONNECT_WITHOUT_DELEGATE_PARAMETERS) return null
    val read = method.getInstruction(call.index - 1)
    val field = read.getReference<FieldReference>()
    if (read.opcode != Opcode.IGET_OBJECT || field?.definingClass != managerType) {
        throw PatchException("No background delegate read before the connect call at ${call.index} in $method")
    }
    return descriptor(field)
}

private fun connectInBackgroundCall(connect: String, delegate: String?) = if (delegate == null) {
    "invoke-virtual { p0, v1, v0 }, $connect"
} else {
    """
        iget-object v4, p0, $delegate
        invoke-virtual { p0, v4, v1, v0 }, $connect
    """
}

internal fun hookNotificationReceiver(onReceive: String) {
    val receiver = NotificationReceiverFingerprint.match()
    val afterInjection = receiver.instructionMatches.first().index + 1
    receiver.method.addInstructions(afterInjection, "invoke-static { p0, p1, p2 }, $onReceive")
}

internal fun hookVpnState(onState: String) = SaveVpnStateFingerprint.match().run {
    val (_, nameRead, saveCall) = instructionMatches
    val state = nameRead.getInstruction<TwoRegisterInstruction>().registerB
    method.addInstructions(saveCall.index + 1, "invoke-static { v$state }, $onState")
}

internal fun disconnectTriggerType() = LogoutTriggerFingerprint.classDef.run {
    superclass ?: throw PatchException("The logout trigger $type has no superclass")
}

internal fun hookUserDisconnect(onUserDisconnect: String) =
    connectionDisconnectFingerprint(disconnectTriggerType()).method
        .addInstructions(0, "invoke-static { }, $onUserDisconnect")

internal val vpnConnectionPatch = patch {
    dependsOn(protonVpnConnectionExtensionPatch)

    execute {
        val connect = ConnectionManagerConnectFingerprint.match()
        val managerType = connect.classDef.type
        val (_, guestCheck, lastIntentStore) = connect.instructionMatches
        val guestType = guestCheck.instruction.getReference<TypeReference>()!!.type
        val lastIntent = lastIntentStore.fieldReference
        val intentType = lastIntent.type

        val smartProtocol = SmartProtocolConnectFingerprint.match()
        val (toAnyCall, newTrigger, _, triggerEnumRead, triggerConstructorCall) = smartProtocol.instructionMatches
        val connectCall = smartProtocol.instructionMatches.last()
        val toAnyConnectIntent = descriptor(toAnyCall.methodReference)
        val triggerType = newTrigger.instruction.getReference<TypeReference>()!!.type
        val triggerEnum = descriptor(triggerEnumRead.fieldReference)
        val triggerConstructor = descriptor(triggerConstructorCall.methodReference)
        val connectInBackground = descriptor(connectCall.methodReference)
        val backgroundDelegate = backgroundDelegateRead(smartProtocol.method, connectCall, managerType)

        val toData = descriptor(connectIntentToDataFingerprint(intentType).match().method)

        val receiver = NotificationReceiverFingerprint.classDef
        val managerField = receiver.fields.single { it.type == managerType }

        mutableClassDefBy(VPN_CONNECTION).apply {
            replaceStub("receiverClass", 1, "const-class v0, ${receiver.type}\nreturn-object v0")
            replaceStub("isGuestHole", 2, "instance-of v0, p0, $guestType\nreturn v0")
            replaceStub(
                "lastConnectIntent",
                2,
                """
                    check-cast p0, $managerType
                    iget-object v0, p0, ${descriptor(lastIntent)}
                    return-object v0
                """,
            )
            replaceStub(
                "connectIntentData",
                2,
                """
                    check-cast p0, $intentType
                    invoke-static { p0 }, $toData
                    move-result-object v0
                    return-object v0
                """,
            )
            replaceStub(
                "connect",
                8,
                """
                    check-cast p0, $managerType
                    check-cast p1, $CONNECT_INTENT_DATA
                    invoke-static { p1 }, $toAnyConnectIntent
                    move-result-object v1
                    new-instance v0, $triggerType
                    sget-object v3, $triggerEnum
                    invoke-direct { v0, v3, p2 }, $triggerConstructor
                    ${connectInBackgroundCall(connectInBackground, backgroundDelegate)}
                    return-void
                """,
            )
            replaceStub(
                "receiverConnectionManager",
                2,
                """
                    check-cast p0, ${receiver.type}
                    iget-object v0, p0, ${descriptor(managerField)}
                    return-object v0
                """,
            )
        }
    }
}

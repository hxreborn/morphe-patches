/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.pause

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint
import app.morphe.patches.protonvpn.misc.connection.connectionDisconnectFingerprint
import app.morphe.patches.protonvpn.misc.connection.hookNotificationReceiver
import app.morphe.patches.protonvpn.misc.connection.vpnConnectionPatch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonPauseVpnExtensionPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.adoptChild
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val PAUSE_VPN = "Lapp/hxreborn/extension/protonvpn/pause/PauseVpn;"
private const val ON_CONNECT = "$PAUSE_VPN->onConnect(Ljava/lang/Object;Ljava/lang/Object;)V"
private const val ON_RECEIVE =
    "$PAUSE_VPN->onReceive(Ljava/lang/Object;Landroid/content/Context;Landroid/content/Intent;)V"
private const val SNAPSHOT_STATES = "Lapp/hxreborn/extension/protonvpn/pause/SnapshotStates;"
private const val PAUSE_BUTTON_PRESS = "Lapp/hxreborn/extension/protonvpn/pause/PauseButtonPress;"
private const val PAUSE_NOTIFICATION = "Lapp/hxreborn/extension/protonvpn/pause/PauseNotification;"
private const val PAUSE_VPN_ROWS = "Lapp/hxreborn/extension/protonvpn/pause/PauseVpnRows;"
private const val PREPARE_PAUSE_BUTTON = "$PAUSE_VPN->preparePauseButton()Ljava/lang/String;"
private const val CONNECT_LABEL = "$PAUSE_VPN->connectLabel(Ljava/lang/String;)Ljava/lang/String;"
private const val CLICK_ACTION = "$PAUSE_VPN->clickAction(Ljava/lang/Class;)Ljava/lang/Object;"
private const val PAUSE_BUTTON_MODIFIER = "$PAUSE_VPN->pauseButtonModifier(Ljava/lang/Object;)Ljava/lang/Object;"
private const val PAUSED_NOTIFICATION_ICON = "ic_vpn_status_disconnected"
private const val USE_EXACT_ALARM_PERMISSION = "android.permission.USE_EXACT_ALARM"
private const val SCHEDULE_EXACT_ALARM_PERMISSION = "android.permission.SCHEDULE_EXACT_ALARM"
private const val LAST_SCHEDULE_EXACT_ALARM_SDK = "32"
private const val STRING = "Ljava/lang/String;"
private const val SPACER_HEIGHT_DP = 8
private const val BUTTON_CHANGED_UNCERTAIN = 0x0
private const val BUTTON_DEFAULT_ENABLED = 0x18
private const val BUTTON_PARAMETER_COUNT = 7

private fun addPauseButton() {
    val match = ConnectionCardButtonsFingerprint.match()
    val (_, tagCall, disconnectButton, _, connectText) = match.instructionMatches
    val (heightCall, spacerCall) = match.instructionMatches.takeLast(2)
    val modifierType = tagCall.methodReference.returnType
    val height = descriptor(heightCall.methodReference)
    val spacer = spacerCall.methodReference
    val spacerParameters = spacer.parameterTypes.map(CharSequence::toString)
    val composerType = spacerParameters.single { it != modifierType }
    val button = disconnectButton.methodReference
    val buttonFunction = descriptor(button)
    val parameters = button.parameterTypes.map(CharSequence::toString)
    if (parameters.size != BUTTON_PARAMETER_COUNT) {
        throw PatchException("Unexpected button signature $buttonFunction")
    }
    val clickType = parameters.single { it != modifierType && it != composerType && it.startsWith("L") && it != STRING }

    val call = match.method.getInstruction<RegisterRangeInstruction>(disconnectButton.index)
    fun register(parameter: Int) = "v${call.startRegister + parameter}"
    val changed = register(0)
    val defaults = register(1)
    val modifier = register(parameters.indexOf(modifierType))
    val composer = register(parameters.indexOf(composerType))
    val text = register(parameters.indexOf(STRING))
    val onClick = register(parameters.indexOf(clickType))
    val enabled = register(parameters.indexOf("Z"))
    val last = register(parameters.lastIndex)

    val connectLabel = match.method.getInstruction<OneRegisterInstruction>(connectText.index).registerA
    match.method.addInstructions(
        connectText.index + 1,
        """
            invoke-static { v$connectLabel }, $CONNECT_LABEL
            move-result-object v$connectLabel
        """,
    )

    val spacerArguments = spacerParameters.map { if (it == modifierType) text else composer }
    match.method.addInstructions(
        disconnectButton.index + 1,
        pauseButtonSmali(
            PauseButtonRegisters(changed, defaults, text, onClick, enabled, modifier, last),
            spacerArguments,
            PauseButtonCalls(height, descriptor(spacer), buttonFunction, clickType, modifierType),
        ),
    )
    replacePointerInputStubs(modifierType)
}

private fun replacePointerInputStubs(modifierType: String) {
    val pointerInput = PointerInputModifierFingerprint.method
    if (pointerInput.parameterTypes.first() != modifierType || pointerInput.returnType != modifierType) {
        throw PatchException("The pointer input modifier ${descriptor(pointerInput)} does not take $modifierType")
    }
    mutableClassDefBy(PAUSE_BUTTON_PRESS).apply {
        replaceStub("pointerInputHandlerType", 1, "const-class v0, $POINTER_INPUT_HANDLER\nreturn-object v0")
        replaceStub(
            "addPointerInput",
            4,
            """
                check-cast p0, $modifierType
                check-cast p2, $POINTER_INPUT_HANDLER
                invoke-static { p0, p1, p2 }, ${descriptor(pointerInput)}
                move-result-object v0
                return-object v0
            """,
        )
    }
}

internal class PauseButtonRegisters(
    val changed: String,
    val defaults: String,
    val text: String,
    val onClick: String,
    val enabled: String,
    val modifier: String,
    val last: String,
)

internal class PauseButtonCalls(
    val height: String,
    val spacer: String,
    val button: String,
    val clickType: String,
    val modifierType: String,
)

internal fun pauseButtonSmali(
    registers: PauseButtonRegisters,
    spacerArguments: List<String>,
    calls: PauseButtonCalls,
): String = with(registers) {
    val (firstSpacerArgument, secondSpacerArgument) = spacerArguments
    """
        move-object/from16 $changed, $modifier
        const $defaults, ${SPACER_HEIGHT_DP.toFloat().toRawBits()}
        invoke-static/range { $changed .. $defaults }, ${calls.height}
        move-result-object $text
        move-object/from16 $changed, $firstSpacerArgument
        move-object/from16 $defaults, $secondSpacerArgument
        invoke-static/range { $changed .. $defaults }, ${calls.spacer}
        invoke-static { }, $PREPARE_PAUSE_BUTTON
        move-result-object $text
        const-class $onClick, ${calls.clickType}
        invoke-static/range { $onClick .. $onClick }, $CLICK_ACTION
        move-result-object $onClick
        check-cast $onClick, ${calls.clickType}
        invoke-static/range { $modifier .. $modifier }, $PAUSE_BUTTON_MODIFIER
        move-result-object $modifier
        check-cast $modifier, ${calls.modifierType}
        const/16 $changed, $BUTTON_CHANGED_UNCERTAIN
        const/16 $defaults, $BUTTON_DEFAULT_ENABLED
        const/16 $enabled, 0x0
        invoke-static/range { $changed .. $last }, ${calls.button}
    """
}

private fun addExactAlarmPermissions() {
    document("AndroidManifest.xml").use { document ->
        document.documentElement.apply {
            adoptChild("uses-permission") { setAttribute("android:name", USE_EXACT_ALARM_PERMISSION) }
            adoptChild("uses-permission") {
                setAttribute("android:name", SCHEDULE_EXACT_ALARM_PERMISSION)
                setAttribute("android:maxSdkVersion", LAST_SCHEDULE_EXACT_ALARM_SDK)
            }
        }
    }
}

private fun addConnectionHooks() {
    val connect = ConnectionManagerConnectFingerprint.match()
    connect.method.addInstructions(0, "invoke-static { p0, p2 }, $ON_CONNECT")

    val trigger = ConnectionCardTriggerFingerprint.match()
    val (_, _, triggerStore) = trigger.instructionMatches
    val triggerBase = trigger.classDef.superclass
        ?: throw PatchException("The connection card trigger ${trigger.classDef.type} has no superclass")
    val disconnect = connectionDisconnectFingerprint(triggerBase).match()
    mutableClassDefBy(PAUSE_VPN).replaceStub(
        "disconnect",
        2,
        """
            check-cast p0, ${connect.classDef.type}
            sget-object v0, ${descriptor(triggerStore.fieldReference)}
            invoke-virtual { p0, v0 }, ${descriptor(disconnect.method)}
            return-void
        """,
    )

    hookNotificationReceiver(ON_RECEIVE)
}

private fun addSnapshotStates() {
    val parcel = SnapshotStateParcelFingerprint.match()
    val (valueRead, policyRead) = parcel.instructionMatches
    val stateType = parcel.classDef.type
    val constructor = SnapshotStateConstructorFingerprint.method
    val setValue = SnapshotStateSetValueFingerprint.method

    mutableClassDefBy(SNAPSHOT_STATES).apply {
        replaceStub(
            "create",
            3,
            """
                new-instance v0, $stateType
                const/4 v1, 0x0
                sget-object v2, ${descriptor(policyRead.fieldReference)}
                invoke-direct { v0, v1, v2 }, ${descriptor(constructor)}
                return-object v0
            """,
        )
        replaceStub(
            "read",
            1,
            """
                check-cast p0, $stateType
                invoke-virtual { p0 }, ${descriptor(valueRead.methodReference)}
                return-void
            """,
        )
        replaceStub(
            "write",
            2,
            """
                check-cast p0, $stateType
                invoke-virtual { p0, p1 }, ${descriptor(setValue)}
                return-void
            """,
        )
    }
}

@Suppress("unused")
val pauseVpnPatch: Patch = patch(
    name = "Pause VPN",
    description = "Adds a Pause button to the connection card. A tap disconnects for the default time, and holding it " +
        "shows other times. A notification counts down to the reconnect and has a Resume button. The VPN reconnects " +
        "to the same location when the time is up.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, vpnConnectionPatch, protonPauseVpnExtensionPatch, addResourcesPatch)

    execute {
        addAppResources("protonvpn")
        markPatchApplied(VPN_SETTINGS_CLASS, "pauseVpn", pauseVpnPatch)
        addExactAlarmPermissions()
        addPauseButton()
        addSnapshotStates()
        addConnectionHooks()
        mutableClassDefBy(PAUSE_NOTIFICATION).replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf("smallIcon" to PAUSED_NOTIFICATION_ICON),
        )
        forwardStub(VPN_SETTINGS_CLASS, "addPauseVpnRows", PAUSE_VPN_ROWS)
    }
}

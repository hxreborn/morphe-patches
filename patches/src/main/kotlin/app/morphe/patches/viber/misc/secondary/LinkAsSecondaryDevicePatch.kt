/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.secondary

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SECONDARY_MODE_RESET_SITES = 4

private fun Match.filterBackupPermissions() {
    val permissionsStore = instructionMatches.last()
    val register = (permissionsStore.instruction as TwoRegisterInstruction).registerA
    method.addInstructionsAtControlFlowLabel(
        permissionsStore.index,
        """
            invoke-static { v$register }, $VIBER_SETTINGS_CLASS->filterBackupPermissions([Ljava/lang/String;)[Ljava/lang/String;
            move-result-object v$register
        """,
    )
}

@Suppress("unused")
val linkAsSecondaryDevicePatch: Patch = patch(
    name = "Link as secondary device",
    description = "Starts a Clone app copy as a device linked to your main Viber phone. " +
        "Viber hides Add contact and Hide chat on linked devices.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    val linkWithoutCloneApp by booleanOption(
        key = "linkWithoutCloneApp",
        default = false,
        title = "Link without Clone app",
        description = "Also starts a normal install as a linked device, for a second phone with the same number. " +
            "When off, a normal install activates as your main phone.",
    )

    execute {
        markPatchApplied("linkAsSecondaryDevice", linkAsSecondaryDevicePatch)
        val activateAsSecondaryCall = if (linkWithoutCloneApp == true) {
            "$VIBER_SETTINGS_CLASS->activateAsSecondary(Z)Z"
        } else {
            "$VIBER_SETTINGS_CLASS->activateCloneAsSecondary(Z)Z"
        }
        val secondaryDefault = SecondaryModeDefaultFingerprint.match()
        val (tabletCall, defaultTabletResult) = secondaryDefault.instructionMatches
        val tabletCheck = tabletCall.instruction.getReference<MethodReference>()!!
        secondaryDefault.method.addFilterCallAfter(defaultTabletResult.index, activateAsSecondaryCall)

        val setSecondaryMode = SetSecondaryModeFingerprint.originalMethod
        secondaryModeResetFingerprint(tabletCheck, setSecondaryMode)
            .matchAll(SECONDARY_MODE_RESET_SITES..SECONDARY_MODE_RESET_SITES)
            .forEach { match ->
                val (_, tabletResult) = match.instructionMatches
                match.method.addFilterCallAfter(tabletResult.index, activateAsSecondaryCall)
            }

        val (secondaryModeCall) = SecondaryPlatformNameFingerprint.match().instructionMatches
        val secondaryModeGetter = secondaryModeCall.instruction.getReference<MethodReference>()!!
        val backupAvailability = secondaryBackupAvailabilityFingerprint(secondaryModeGetter).match()
        backupAvailability.run {
            val (_, secondaryResult) = instructionMatches
            method.addFilterCallAfter(secondaryResult.index, "$VIBER_SETTINGS_CLASS->restrictBackupToPrimary(Z)Z")
        }
        backupAccountPermissionsFingerprint(backupAvailability.originalMethod.definingClass)
            .match().filterBackupPermissions()
        val (permissionHelperRead) = BackupAccountPermissionRequestFingerprint.match().instructionMatches
        val permissionHelperClass = permissionHelperRead.instruction.getReference<FieldReference>()!!.type
        backupAccountPermissionHelperFingerprint(permissionHelperClass).match().filterBackupPermissions()
        RegistrationDeviceTypeFingerprint.match().run {
            val (_, _, tabletResult) = instructionMatches
            val register = (tabletResult.instruction as OneRegisterInstruction).registerA
            method.addInstructions(
                tabletResult.index + 1,
                """
                    if-nez v$register, :registration_device_type_resolved
                    invoke-static {}, $secondaryModeGetter
                    move-result v$register
                """,
                ExternalLabel("registration_device_type_resolved", method.getInstruction(tabletResult.index + 1)),
            )
        }
    }
}

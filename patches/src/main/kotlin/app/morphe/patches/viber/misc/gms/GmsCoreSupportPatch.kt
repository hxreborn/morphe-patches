/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.gms

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.MICROG_REQUIREMENT
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patches.shared.misc.extension.viberGmsCoreSupportExtensionPatch
import app.morphe.patches.shared.misc.extension.viberSettingsExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/viber/gms/ChooseAccountIntent;"
private const val ACCOUNT_REQUEST_CLASS = "Lapp/hxreborn/extension/viber/gms/GmsCoreAccountRequest;"

private fun Match.redirectAccountsByType() {
    val (accountsByTypeCall) = instructionMatches
    val call = accountsByTypeCall.instruction as FiveRegisterInstruction

    method.replaceInstruction(
        accountsByTypeCall.index,
        "invoke-static { v${call.registerC}, v${call.registerD} }, $ACCOUNT_REQUEST_CLASS->getAccountsByType(Landroid/accounts/AccountManager;Ljava/lang/String;)[Landroid/accounts/Account;",
    )
}

private val systemAccountChooserPatch = patch {
    dependsOn(viberGmsCoreSupportExtensionPatch, viberSettingsExtensionPatch)
    execute {
        markPatchApplied("gmsCoreSupport", gmsCoreSupportPatch)
        GoogleAccountListFingerprint.match().redirectAccountsByType()
        GoogleAccountCredentialFingerprint.match().redirectAccountsByType()

        GmsAccountPickerIntentFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
            val intentRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA

            addInstructions(
                returnIndex,
                """
                    invoke-static { v$intentRegister }, $EXTENSION_CLASS->fromGmsPickerIntent(Landroid/content/Intent;)Landroid/content/Intent;
                    move-result-object v$intentRegister
                """,
            )
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch: Patch =
    gmsCoreSupportPatchFor(
        AppCompatibilities.VIBER,
        spoofSignaturePatch,
        systemAccountChooserPatch,
        description = "Signs in through MicroG instead of Google Play Services. " +
            "Google Drive backup and restore work only with this patch. $MICROG_REQUIREMENT",
    )

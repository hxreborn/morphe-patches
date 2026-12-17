/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.validate
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patches.imo.misc.signin.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatchFor
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import app.morphe.patches.shared.misc.extension.imoGmsCoreSupportExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/imo/gms/AccountChooser;"

private val accountChooserPatch = patch {
    dependsOn(imoGmsCoreSupportExtensionPatch)
    execute {
        if (validate) AddAccountCallFingerprint.matchAll(2..2)

        AddAccountCallFingerprint.matchAllMethodIndicesForEach { index ->
            val call = getInstruction<RegisterRangeInstruction>(index)
            val lastRegister = call.startRegister + call.registerCount - 1
            replaceInstruction(
                index,
                "invoke-static/range { v${call.startRegister} .. v$lastRegister }, $EXTENSION_CLASS->chooseAccount(" +
                    "Landroid/accounts/AccountManager;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;" +
                    "Landroid/os/Bundle;Landroid/app/Activity;Landroid/accounts/AccountManagerCallback;" +
                    "Landroid/os/Handler;)Landroid/accounts/AccountManagerFuture;",
            )
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.IMO,
    spoofSignaturePatch,
    accountChooserPatch,
    additionalCompatibilities = listOf(AppCompatibilities.IMO_HD),
)

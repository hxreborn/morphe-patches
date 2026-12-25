/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.allinonecalculator.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.GMS_CORE_SIGN_IN_CLASS
import app.morphe.patches.shared.misc.gms.MICROG_SIGN_IN_DESCRIPTION
import app.morphe.patches.shared.misc.gms.bindGmsCoreSignInTypes
import app.morphe.patches.shared.misc.gms.gmsCoreSpoofedSignaturePatch
import app.morphe.patches.shared.misc.gms.microGSignInExtensionPatch
import app.morphe.patches.shared.misc.gms.microGVersionOption
import app.morphe.patches.shared.misc.gms.redirectGmsPackageToGmsCore
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch

private const val REQUEST_PARAMS_CLASS =
    "Lio/flutter/plugins/googlesignin/GetCredentialRequestParams;"

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = MICROG_SIGN_IN_DESCRIPTION,
) {
    dependsOn(microGSignInExtensionPatch)
    compatibleWith(AppCompatibilities.ALL_IN_ONE_CALCULATOR)
    microGVersionOption()

    dependsOn(removePairipVirtualizationPatch, gmsCoreSpoofedSignaturePatch)

    execute {
        bindGmsCoreSignInTypes()

        GetCredentialFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $DELEGATE_CLASS->getActivity()Landroid/app/Activity;
                move-result-object v0
                invoke-virtual { p1 }, $REQUEST_PARAMS_CLASS->getServerClientId()Ljava/lang/String;
                move-result-object v1
                invoke-static { v0, v1, p2 }, $GMS_CORE_SIGN_IN_CLASS->getCredential(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/Object;)V
                return-void
            """,
        )
    }

    finalize {
        redirectGmsPackageToGmsCore()
    }
}

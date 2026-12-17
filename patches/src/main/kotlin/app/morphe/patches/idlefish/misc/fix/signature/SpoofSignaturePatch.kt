/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.idlefish.misc.fix.signature

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofSignature
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.extension.sharedSecurityContextExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedSignatureExtensionPatch

private const val APPLICATION_CLASS = "Lcom/taobao/idlefish/TaoBaoApplication;"

val spoofSignaturePatch = patch {
    dependsOn(sharedSecurityContextExtensionPatch, sharedSignatureExtensionPatch)
    compatibleWith(AppCompatibilities.IDLEFISH)

    dependsOn(signingDataPatch)

    execute {
        spoofSignature(APPLICATION_CLASS)
        val initializer = SecurityContextInitializerFingerprint.method
        val contextRegister = initializer.parameterRegister(0)
        initializer.addInstructions(
            0,
            """
                invoke-static { $contextRegister }, Lapp/hxreborn/extension/shared/signature/SecurityContext;->wrap(Landroid/content/Context;)Landroid/content/Context;
                move-result-object $contextRegister
            """,
        )
    }
}

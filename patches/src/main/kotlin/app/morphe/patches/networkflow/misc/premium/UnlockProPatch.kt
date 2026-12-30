/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.networkflow.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.networkflow.misc.fix.signature.disableArchiveSignatureCheckPatch
import app.morphe.patches.networkflow.misc.fix.signature.disableNativeChecksPatch
import app.morphe.patches.networkflow.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.networkflow.shared.APPLICATION_CLASS
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock pro",
    description = "Unlocks the full app ranking, all usage periods and date ranges, the Total Speed " +
        "notification layout, colourful Home cards and unlimited data plans. Removes ads. Requires an arm64 device.",
) {
    compatibleWith(AppCompatibilities.NETWORKFLOW)
    availability(requireArm64)

    dependsOn(spoofSignaturePatch, disableArchiveSignatureCheckPatch, disableNativeChecksPatch)

    execute {
        val provenProStatusFactory = ProvenProStatusFactoryFingerprint.matchOrNull()?.method
        if (provenProStatusFactory != null) {
            val sourceClass = provenProStatusFactory.parameterTypes.first().toString()
            provenProStatusConstructorFingerprint(provenProStatusFactory.returnType, sourceClass)
                .method
                .keepProvenLifetimeStatus(sourceClass)
        } else {
            ProStatusDefaultConstructorFingerprint.method.addInstructions(0, "const/4 p1, 0x0")
        }
    }
}

private fun MutableMethod.keepProvenLifetimeStatus(sourceClass: String) = addInstructions(
    0,
    """
        const-string p1, "LIFETIME"
        invoke-static { p1 }, $sourceClass->valueOf(Ljava/lang/String;)$sourceClass
        move-result-object p1
        const-wide/16 p2, 0x0
        const/4 p4, 0x0
        invoke-static { p4, p2, p3 }, $APPLICATION_CLASS->$PRO_STATUS_PROOF_METHOD(IJ)J
        move-result-wide p4
    """,
)

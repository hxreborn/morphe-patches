/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notein.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.notein.misc.integrity.disablePlayIntegrityDialogPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro features and removes the notebook limit. AI is not included.",
) {
    compatibleWith(AppCompatibilities.NOTEIN)
    dependsOn(removePairipProtectionPatch, disablePlayIntegrityDialogPatch, spoofCertificateHeaderPatch)

    execute {
        MembershipGetTierFingerprint.method.apply {
            addInstructions(
                0,
                """
                    sget-object p0, $returnType->PRO:$returnType
                    return-object p0
                """,
            )
        }
    }
}

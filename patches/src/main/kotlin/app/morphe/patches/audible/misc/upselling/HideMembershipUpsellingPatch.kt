/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audible.misc.upselling

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val hideMembershipUpsellingPatch = patch(
    name = "Hide membership upselling",
    description = "Hides the membership promotion on the Home screen and the free trial bottom sheet.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.AUDIBLE)

    execute {
        BookwallSectionMapperFingerprint.method.returnEarly(null)

        AppHomeBottomSheetCoordinatorFingerprint.method
            .addInstruction(0, "const/4 p1, 0x1")
    }
}

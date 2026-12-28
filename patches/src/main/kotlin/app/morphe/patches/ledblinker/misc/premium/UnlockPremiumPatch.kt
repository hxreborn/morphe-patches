/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ledblinker.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val LIFETIME_LICENSE = 1

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks pocket mode, notification history and statistics, removes ads " +
        "and skips the ad consent form at start.",
) {
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.LED_BLINKER)

    execute {
        LifetimeLicenseStateFingerprint.method.returnEarly(LIFETIME_LICENSE)
        SetupFullVersionFingerprint.method.addInstruction(0, "const/4 p1, 0x1")

        ShowConsentFormFingerprint.method.apply {
            addInstructions(
                0,
                """
                    if-nez p1, :requested_by_user
                    return-void
                """,
                ExternalLabel("requested_by_user", getInstruction(0)),
            )
        }
    }
}

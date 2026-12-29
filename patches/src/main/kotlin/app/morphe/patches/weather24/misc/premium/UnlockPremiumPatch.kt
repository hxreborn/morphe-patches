/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.weather24.misc.settings.markPatchApplied
import app.morphe.patches.weather24.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val VOUCHER_EXPIRE_DATE = "2099-12-31T12:00:00Z"

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Removes banner, interstitial and video ads and unlocks the premium weather icons.",
) {
    dependsOn(spoofCertificateHeaderPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.WEATHER24)

    execute {
        markPatchApplied("unlockPremium", unlockPremiumPatch)
        val expireDateRead = VoucherExpireDateFingerprint.match()
        val (_, _, moveResult) = expireDateRead.instructionMatches
        val expireDateRegister = moveResult.getInstruction<OneRegisterInstruction>().registerA
        expireDateRead.method.addInstruction(
            moveResult.index + 1,
            "const-string v$expireDateRegister, \"$VOUCHER_EXPIRE_DATE\"",
        )
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.periodcalendar.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks Premium and the cycle synchronization workbook. Removes ads.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.PERIOD_CALENDAR)

    execute {
        IsProFingerprint.method.returnEarly(true)
        IsAdFreeFingerprint.method.returnEarly(true)

        val workbook = WorkbookPurchasedFingerprint.match()
        val (_, ownershipResult) = workbook.instructionMatches
        val ownershipCheckIndex = ownershipResult.index
        val ownedRegister = workbook.method.getInstruction<OneRegisterInstruction>(ownershipCheckIndex).registerA
        workbook.method.addInstruction(ownershipCheckIndex + 1, "const/4 v$ownedRegister, 0x1")
    }
}

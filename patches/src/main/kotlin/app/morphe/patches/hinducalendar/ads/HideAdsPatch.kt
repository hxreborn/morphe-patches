/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hinducalendar.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.hinducalendar.misc.pairip.restoreReminderReceiversPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes banner and interstitial ads and the Remove Ads menu item.",
) {
    compatibleWith(AppCompatibilities.HINDU_CALENDAR)

    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreReminderReceiversPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        val match = OnQueryPurchasesResponseFingerprint.match()
        val (_, _, isEmptyResult) = match.instructionMatches
        val register = isEmptyResult.getInstruction<OneRegisterInstruction>().registerA

        match.method.addInstruction(isEmptyResult.index + 1, "const/4 v$register, 0x0")
    }
}

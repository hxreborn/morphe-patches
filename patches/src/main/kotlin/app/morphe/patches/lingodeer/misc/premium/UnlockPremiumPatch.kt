/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.lingodeer.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.lingodeer.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.requireArm64
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks every course, lesson and practice mode.",
) {
    compatibleWith(AppCompatibilities.LINGODEER)

    availability(requireArm64)

    dependsOn(removePairipVirtualizationPatch, removePairipProtectionPatch, spoofSignaturePatch)

    execute {
        val (match, forcedResult) = PremiumStateFingerprint.matchOrNull()?.let { it to 0 }
            ?: (AccountPremiumStateFingerprint.match() to 1)
        val (_, _, _, accountCheckResult) = match.instructionMatches
        val register = accountCheckResult.getInstruction<OneRegisterInstruction>().registerA
        match.method.replaceInstruction(accountCheckResult.index, "const/4 v$register, 0x$forcedResult")
    }
}

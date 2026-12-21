/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.arcplayer.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the pure black theme and custom subtitle fonts, and removes the premium prompts.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ARC_PLAYER)

    execute {
        val premiumStateInit = PremiumStateInitFingerprint.match()
        val (_, _, premiumWrite) = premiumStateInit.instructionMatches
        val premiumRegister = premiumWrite.getInstruction<OneRegisterInstruction>().registerA

        premiumStateInit.method.addInstruction(premiumWrite.index, "const/4 v$premiumRegister, 0x1")
    }
}

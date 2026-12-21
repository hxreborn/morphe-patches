/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quranify.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.quranify.misc.integrity.bypassIntegrityCheckPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.revenuecat.grantRevenueCatEntitlements
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch

private const val ENTITLEMENT = "Quranify Premium"
private const val PRODUCT = "quranify_premium"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks downloading every surah, lyrics and tafsir, Android Auto, " +
        "background playback controls, and insights. Removes the Free Premium challenge " +
        "section from Settings.",
) {
    dependsOn(sharedRevenuecatExtensionPatch, spoofCertificateHeaderPatch)
    dependsOn(bypassIntegrityCheckPatch, removePairipProtectionPatch)
    compatibleWith(AppCompatibilities.QURANIFY)

    execute {
        grantRevenueCatEntitlements(ENTITLEMENT to PRODUCT)

        val settingsSections = SettingsSectionsFingerprint.match()
        val (_, _, _, _, arrayMatch) = settingsSections.instructionMatches
        val arrayRange = arrayMatch.getInstruction<RegisterRangeInstruction>()
        val arrayRegisters = arrayRange.startRegister until arrayRange.startRegister + arrayRange.registerCount
        val firstRegister = arrayRegisters.first
        val lastRegister = arrayRegisters.last
        val arrayType = arrayMatch.getInstruction<ReferenceInstruction>().reference
        val shiftDownByOne = (firstRegister + 1 until lastRegister)
            .joinToString("\n") { "move-object v$it, v${it + 1}" }

        settingsSections.method.replaceInstruction(
            arrayMatch.index,
            "filled-new-array/range {v$firstRegister .. v${lastRegister - 1}}, $arrayType",
        )
        settingsSections.method.addInstructions(arrayMatch.index, shiftDownByOne)
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.klassikradio.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the premium music channels, on-demand playback and unlimited track skipping, " +
        "and hides the trial banner. Requires a signed-in account.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.KLASSIK_RADIO)

    execute {
        val subscriptionType = SubscriptionTypeFingerprint.match()
        val (_, premiumEnumStore) = subscriptionType.instructionMatches
        val premium = premiumEnumStore
            .getInstruction<ReferenceInstruction>()
            .getReference<FieldReference>()!!

        contractConstructorFingerprint(subscriptionType.classDef.type).match().apply {
            val (subscriptionStore) = instructionMatches
            val index = subscriptionStore.index
            val register = method.getInstruction<TwoRegisterInstruction>(index).registerA

            method.addInstruction(index, "sget-object v$register, $premium")
        }

        SectionTypeDecoderFingerprint.match().apply {
            val (_, _, sectionOrdinal) = instructionMatches
            val index = sectionOrdinal.index
            val register = method.getInstruction<OneRegisterInstruction>(index).registerA

            method.addInstruction(index + 1, "const/4 v$register, 0x0")
        }

        SkipToStringFingerprint.match().classDef.methods
            .single { it.name == "<init>" && it.parameterTypes == listOf("I", "Z") }
            .addInstructions(
                0,
                """
                    if-gtz p1, :has_skips
                    const/4 p1, 0x1
                    :has_skips
                    const/4 p2, 0x1
                """,
            )
    }
}

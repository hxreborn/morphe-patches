/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.atvlauncher.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.atvlauncher.misc.fix.signature.spoofSignerPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features and removes the 14-day trial. Gallery setup downloads are not unlocked.",
) {
    compatibleWith(AppCompatibilities.ATVLAUNCHER)
    dependsOn(spoofSignerPatch)

    execute {
        val setter = LicenceStateSetterFingerprint.method
        val proLicenceType = proLicenceToStringFingerprint(setter.parameterTypes.first().toString()).classDef.type
        val proLicenceConstructor = proLicenceConstructorFingerprint(proLicenceType).originalMethod
        val newProLicenceSmali = """
            new-instance t0, $proLicenceType
            const-string t1, "morphe"
            const/4 t2, 0x1
            const/4 t3, 0x5
            const/4 t4, 0x0
            invoke-direct { t0, t1, t2, t3, t4 }, ${descriptor(proLicenceConstructor)}
        """

        setter.addInstructions(
            0,
            """
                $newProLicenceSmali
                move-object p1, t0
            """,
        )

        val (constructorReturn) = LicenceConstructorFingerprint.instructionMatches
        LicenceConstructorFingerprint.method.addInstructions(
            constructorReturn.index,
            """
                $newProLicenceSmali
                invoke-virtual { p0, t0, t4 }, $setter
            """,
        )
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.blockit.misc.parachutes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.extension.blockitFreeParachutesExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/blockit/parachutes/ParachutePacks;"

@Suppress("unused")
val freeParachutesPatch = patch(
    name = "Free parachutes",
    description = "Adds parachute packs without a purchase.",
) {
    dependsOn(blockitFreeParachutesExtensionPatch)
    compatibleWith(AppCompatibilities.BLOCKIT)

    dependsOn(removePairipProtectionPatch)

    execute {
        val refreshMethodName = ParachutesBoughtFingerprint.method.name
        val listenerTypes = ParachutesBoughtFingerprint.classDef.interfaces
        val preferences = ParachuteCountSetterFingerprint.method
        val getter = ParachuteCountGetterFingerprint.method
        val billingClass = LaunchPurchaseFingerprint.classDef
        val listenerField = billingClass.fields.single { field ->
            field.type in listenerTypes && classDefBy(field.type).methods.any {
                it.name == refreshMethodName && it.parameterTypes.isEmpty()
            }
        }
        val preferencesField = billingClass.fields.single { it.type == preferences.definingClass }
        val billingType = billingClass.type

        LaunchPurchaseFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->size(Ljava/lang/String;)I
                move-result v0
                if-eqz v0, :launch
                iget-object v1, p0, $billingType->${preferencesField.name}:${preferencesField.type}
                invoke-virtual { v1 }, ${getter.definingClass}->${getter.name}()I
                move-result v2
                add-int/2addr v0, v2
                invoke-virtual { v1, v0 }, ${preferences.definingClass}->${preferences.name}(I)V
                iget-object v1, p0, $billingType->${listenerField.name}:${listenerField.type}
                if-eqz v1, :done
                invoke-interface { v1 }, ${listenerField.type}->$refreshMethodName()V
                :done
                return-void
            """,
            ExternalLabel("launch", LaunchPurchaseFingerprint.method.getInstruction(0)),
        )
    }
}

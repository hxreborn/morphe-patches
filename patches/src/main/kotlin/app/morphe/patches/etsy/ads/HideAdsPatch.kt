/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.etsy.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.etsyHideAdsExtensionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val BOX_DATA_CLASS =
    "Lcom/etsy/android/ui/search/component/model/BoxApiModel\$Data;"
private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/etsy/ads/EtsyAdsFilter;"

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes promoted listings and the \"with Ads\" label from search results.",
) {
    dependsOn(etsyHideAdsExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.ETSY)
    execute {
        SearchGridBoxFingerprint.method.apply {
            val index = indexOfFirstInstructionOrThrow {
                opcode == Opcode.IGET_OBJECT &&
                    getReference<FieldReference>()?.let { field ->
                        field.definingClass == BOX_DATA_CLASS &&
                            field.type == "Ljava/util/List;"
                    } == true
            }
            val register = getInstruction<TwoRegisterInstruction>(index).registerA

            addInstructions(
                index + 1,
                "invoke-static { v$register }, $EXTENSION_CLASS->removeAds(Ljava/util/List;)Ljava/util/List;\n" +
                    "move-result-object v$register",
            )
        }

        SearchHeaderFingerprint.method.addInstructions(0, "const/4 p2, 0x0")
    }
}

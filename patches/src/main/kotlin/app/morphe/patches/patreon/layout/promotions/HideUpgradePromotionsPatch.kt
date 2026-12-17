/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.promotions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.featureflags.featureFlagsPatch
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.patreon.misc.settings.markFeaturePatched
import app.morphe.patches.patreon.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val UPGRADE_PROMOTIONS_CLASS = "${PATREON_EXTENSION_PACKAGE}promotions/UpgradePromotions;"

@Suppress("unused")
val hideUpgradePromotionsPatch: Patch = patch(
    name = "Hide upgrade promotions",
    description = "Removes upgrade, rejoin and gift banners, upsell sheets, social proof and the in-feed survey.",
) {
    compatibleWith(AppCompatibilities.PATREON)

    dependsOn(patchesSettingsPatch, featureFlagsPatch)

    execute {
        markFeaturePatched(UPGRADE_PROMOTIONS_CLASS, hideUpgradePromotionsPatch)

        FeedBannerCardFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { }, $UPGRADE_PROMOTIONS_CLASS->isHidden()Z
                    move-result v0
                    if-eqz v0, :keep_banner
                    const/4 v0, 0x0
                    return-object v0
                """,
                ExternalLabel("keep_banner", getInstruction(0)),
            )
        }

        val upsellSheetState = UpsellSheetStateToStringFingerprint.classDef
        upsellStateDispatcherFingerprint(upsellSheetState.type).method.apply {
            val stateRegister = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
            val returnInstructions = if (returnType == "V") {
                "return-void"
            } else {
                val unit = instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                    .first { it.definingClass == "Lkotlin/Unit;" }
                "sget-object v0, ${descriptor(unit)}\nreturn-object v0"
            }
            addInstructions(
                0,
                """
                    invoke-static { }, $UPGRADE_PROMOTIONS_CLASS->isHidden()Z
                    move-result v0
                    if-eqz v0, :keep_state
                    instance-of v0, $stateRegister, ${upsellSheetState.type}
                    if-eqz v0, :keep_state
                    $returnInstructions
                """,
                ExternalLabel("keep_state", getInstruction(0)),
            )
        }
    }
}

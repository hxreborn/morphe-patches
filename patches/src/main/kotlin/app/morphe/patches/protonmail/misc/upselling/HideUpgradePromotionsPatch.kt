/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.upselling

import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.instanceOf
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonmail.misc.banner.answerAutoDeleteBannerCheck
import app.morphe.patches.protonmail.misc.banner.autoDeleteBannerStatePatch
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonUpgradePromotionRowsExtensionPatch
import app.morphe.patches.shared.misc.proton.UPSELLING_VISIBILITY_CLASS
import app.morphe.patches.shared.misc.proton.markUpgradePromotionsPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.returnVoidWhenUpsellingHidden
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private val unhandledSidebarUpsellingPatch = patch {
    execute {
        val declared = document(resourceFile("res/values/public.xml").inputStream()).use { document ->
            val resources = document.documentElement.childNodes

            (0 until resources.length)
                .mapNotNull { resources.item(it) as? Element }
                .filter { it.getAttribute("type") == ResourceType.STRING.value }
                .map { it.getAttribute("name") }
                .filter { it.startsWith(SIDEBAR_LABEL_PREFIX) }
                .filterNot { label -> SIDEBAR_NAVIGATION_LABEL_PREFIXES.any(label::startsWith) }
        }

        val unhandled = declared - (SIDEBAR_UPSELLING_LABELS + GMAIL_CARD_LABELS).toSet()

        if (unhandled.isNotEmpty()) {
            throw PatchException("Unhandled sidebar upselling rows: ${unhandled.joinToString()}")
        }
    }
}

@Suppress("unused")
val hideUpgradePromotionsPatch: Patch = patch(
    name = "Hide upgrade promotions",
    description = "Hides upgrade buttons, sidebar promotions, upgrade banners and promotional screens.",
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(protonUpgradePromotionRowsExtensionPatch)
    dependsOn(
        patchesSettingsPatch,
        unhandledSidebarUpsellingPatch,
        autoDeleteBannerStatePatch,
    )

    execute {
        markPatchMetadata("hideUpgradePromotions", hideUpgradePromotionsPatch, withDescription = true)
        markUpgradePromotionsPatched()
        answerAutoDeleteBannerCheck("isUpsellHidden", "$UPSELLING_VISIBILITY_CLASS->isHidden()Z")

        val rows = sidebarUpsellingRowFingerprints.mapNotNull { it.methodOrNull }

        if (rows.isEmpty()) throw PatchException("No sidebar upselling rows matched")

        rows.forEach { it.returnVoidWhenUpsellingHidden() }

        GmailCardFingerprint.method.returnVoidWhenUpsellingHidden()
        skipGmailSpotlight()

        UpgradeUpsellingButtonFingerprint.matchAll(UPGRADE_BUTTON_COUNT..UPGRADE_BUTTON_COUNT).forEach {
            it.method.returnVoidWhenUpsellingHidden()
        }

        val promotionModalShowStates = PromotionModalShowStateFingerprint
            .matchAll(PROMOTION_MODAL_COUNT..PROMOTION_MODAL_COUNT)
            .map { it.classDef.type }
            .toSet()

        val modalShowChecks = anyInstruction(*promotionModalShowStates.map { instanceOf(it) }.toTypedArray())
        with(HomeInterstitialPriorityFingerprint.method) {
            val showChecks = findInstructionIndicesReversed(modalShowChecks)

            if (showChecks.size != PROMOTION_MODAL_COUNT) {
                throw PatchException(
                    "Promotion modal check count mismatch: expected $PROMOTION_MODAL_COUNT, got ${showChecks.size}",
                )
            }

            showChecks.forEach { index ->
                val isShown = getInstruction<TwoRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1,
                    """
                        if-eqz v$isShown, :checked
                        invoke-static { }, $UPSELLING_VISIBILITY_CLASS->isHidden()Z
                        move-result v$isShown
                        xor-int/lit8 v$isShown, v$isShown, 0x1
                    """,
                    ExternalLabel("checked", getInstruction(index + 1)),
                )
            }
        }
    }
}

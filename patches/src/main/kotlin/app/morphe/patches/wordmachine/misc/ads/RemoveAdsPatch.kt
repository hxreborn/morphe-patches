/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wordmachine.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionFilter
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.util.asSequence
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.removeFromParent
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val GHOST_DESCRIPTION_ID = "textView3"

private fun Fingerprint.matchOf(filter: InstructionFilter) = instructionMatches.single { it.filter === filter }

private fun Document.elementWithId(id: String) =
    getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/$id")

private val removeOffersAndRatingPromptsPatch = patch {
    execute {
        document("res/menu/navmenu.xml").use { document ->
            val market = document.elementWithId("nav_market")
            market.setAttribute("android:title", "@string/mrkt_restore_purchase")
            market.parentNode.appendChild(market)
            document.elementWithId("nav_star").removeFromParent()
        }

        document("res/layout/activity_market.xml").use { document ->
            val products = document.getElementsByTagName("include").asSequence().filterIsInstance<Element>()
                .filter { it.getAttribute("layout") == "@layout/item_market_product" }.toList()
                .ifEmpty { throw PatchException("No product cards in activity_market.xml") }
            val offers =
                listOf("pnlProductsError", "progProducts", "txtLifetime").map(document::elementWithId) + products
            val hiddenOffers = document.createElement("FrameLayout").apply {
                setAttribute("android:layout_width", "match_parent")
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:visibility", "gone")
            }
            offers.first().parentNode.insertBefore(hiddenOffers, offers.first())
            offers.forEach(hiddenOffers::appendChild)
        }

        document("res/layout/activity_ghost_teaser.xml").use { document ->
            listOf("btnBuyGhost", "txtVideoInfo").forEach {
                document.elementWithId(it).setAttribute("android:visibility", "gone")
            }
            document.elementWithId("btnWatchVideo").apply {
                setAttribute("android:text", "@string/onboarding_start")
                removeAttribute("android:drawableTop")
            }
            val description = document.elementWithId(GHOST_DESCRIPTION_ID).getAttribute("android:text")
            if (description != "@string/ghst_description") {
                throw PatchException("Unexpected text in @id/$GHOST_DESCRIPTION_ID: $description")
            }
            document.elementWithId("imageView2")
                .setAttribute("android:contentDescription", "@string/ghst_teaser_windowtitle")
        }

        CreateMarketFingerprint.let {
            val title = it.instructionMatches.single()
            val register = title.getInstruction<OneRegisterInstruction>().registerA
            it.method.replaceInstruction(
                title.index,
                "const v$register, ${resourceId(ResourceType.STRING, "mrkt_restore_purchase")}",
            )
        }

        RequestReviewFingerprint.method.returnEarly()
    }
}

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, full-screen and rewarded video ads, the ad consent form, Market offers, " +
        "the Rate App entry and the review prompt. Start on the Ghost Mode page opens Ghost Mode for 15 minutes " +
        "without a video. Restore Purchases replaces Market in the menu.",
) {
    compatibleWith(AppCompatibilities.WORD_FINDER)

    dependsOn(removePairipProtectionPatch, removeOffersAndRatingPromptsPatch)

    execute {
        HideAdsFingerprint.method.returnEarly(true)

        CreateGhostTeaserFingerprint.let {
            it.method.apply {
                listOf(showVideoStatus, greyWatchButton, disableWatchButton, loadRewardedAd).forEach { call ->
                    removeInstruction(it.matchOf(call).index)
                }

                addInstructions(
                    it.matchOf(setGhostTeaserLayout).index + 1,
                    """
                        const t0, ${resourceId(ResourceType.ID, GHOST_DESCRIPTION_ID)}
                        invoke-virtual { p0, t0 }, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
                        move-result-object t0
                        check-cast t0, Landroid/widget/TextView;
                        invoke-virtual { t0 }, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
                        move-result-object t1
                        invoke-virtual { t1 }, Ljava/lang/Object;->toString()Ljava/lang/String;
                        move-result-object t1
                        const-string t2, "\n\n"
                        invoke-virtual { t1, t2 }, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
                        move-result-object t1
                        const/4 t2, 0x0
                        aget-object t1, t1, t2
                        invoke-virtual { t0, t1 }, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
                    """,
                )
            }
        }

        WatchVideoClickFingerprint.let {
            val showAd = it.matchOf(showRewardedAd)
            val createCallback = it.matchOf(createRewardCallback)
            val listener = it.matchOf(createAdListener).instruction.argumentRegister(0)
            val (savedListener, noReward, rewardCallback) = showAd.instruction.argumentRegisters()
            val rewardMethod = EarnGhostRewardFingerprint.method
            val createdCallback = createCallback.instruction.argumentRegister(0)
            val createdType = createCallback.methodReference.definingClass

            if (createdCallback != rewardCallback || createdType != rewardMethod.definingClass) {
                throw PatchException(
                    "Reward callback mismatch: expected ${rewardMethod.definingClass} in v$rewardCallback, " +
                        "found $createdType in v$createdCallback",
                )
            }

            it.method.apply {
                removeInstruction(showAd.index)
                addInstructions(
                    showAd.index,
                    """
                        const/4 v$noReward, 0x0
                        invoke-virtual { v$rewardCallback, v$noReward }, $rewardMethod
                        invoke-virtual { v$savedListener }, ${CloseRewardedAdFingerprint.method}
                    """,
                )
                removeInstruction(it.matchOf(setAdListener).index)
                replaceInstruction(it.matchOf(readAdCallbacks).index, "move-object v$savedListener, v$listener")
                removeInstruction(it.matchOf(skipWithoutAd).index)
            }
        }
    }
}

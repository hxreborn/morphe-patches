/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.okru.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private val DISABLED_AD_FLAG_KEYS = listOf(
    "vk.clips.feed.ad.enabled",
    "vk.clips.static.ads.enabled",
    "vk.clips.market.ads.enabled",
    "vk.clips.banner.carousel.enabled",
    "stream.vkclip.closeable_overlay.advertisement.enabled",
    "vkminiapps.ads.enabled",
    "discussion.advertisement.enabled",
)

private const val RETURN_EMPTY_LIST = """
    invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
    move-result-object t0
    return-object t0
"""

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes sponsored posts, video and clip ads, and ads in messages, notifications, " +
        "discussions, games, music and Dzen.",
) {
    dependsOn(spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.OK)

    execute {
        BindReplaceableBannerFingerprint.method.returnEarly()
        BindBannerLinkFingerprint.method.returnEarly()
        ObtainInstreamAdControllerFingerprint.method.returnEarly(null)

        MyTargetIsLoadCalledFingerprint.method.returnEarly(true)
        MyTargetViewLoadFingerprint.method.returnEarly()

        listOf(ZenLoadAdRequestFingerprint, ZenLoadAdRequestListFingerprint, GamesAdSourcesFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, RETURN_EMPTY_LIST)
        }

        VideoCatalogLoadBannersFingerprint.match().let { match ->
            val (loadBannersRead) = match.instructionMatches
            val register = loadBannersRead.getInstruction<TwoRegisterInstruction>().registerA
            match.method.replaceInstruction(loadBannersRead.index, "const/4 v$register, 0x0")
        }

        DISABLED_AD_FLAG_KEYS.forEach { key ->
            adFlagFingerprint(key).method.returnEarly(false)
        }
    }
}

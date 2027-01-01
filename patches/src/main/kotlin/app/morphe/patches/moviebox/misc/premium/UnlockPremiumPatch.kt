/*
 * Copyright (C) 2026 rushiranpise
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from rushiranpise/morphe-patches:
 * https://github.com/rushiranpise/morphe-patches/commit/636876589815a96ed23979b3a329f5b7826032af
 * Commit 636876589815a96ed23979b3a329f5b7826032af (2026-09-06),
 * patches/src/main/kotlin/app/template/patches/moviebox/phone/MovieBoxPhonePatch.kt
 */
package app.morphe.patches.moviebox.misc.premium

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.moviebox.shared.FREE
import app.morphe.patches.moviebox.shared.MEMBER_PROVIDER
import app.morphe.patches.moviebox.shared.MOVIEBOX_4_0_03
import app.morphe.patches.moviebox.shared.PREMIUM_PROVIDER
import app.morphe.patches.moviebox.shared.UNLIMITED
import app.morphe.patches.moviebox.shared.forPatchedVersion
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ijiami.editIjiamiPayload
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val PREMIUM_MARKER_ASSET = "assets/hx_unlock_premium"
private const val PREMIUM_MARKER_CONTENT = "unlocked"

private const val PREMIUM_MEMBER_TYPE = 2
private const val DAYS_LEFT = 9999
private const val NO_AD_UNLOCKS = 0
private const val DOWNLOAD_RESOLUTIONS = 5

private const val MEMBER_CHECK_RESULT = "Lcom/transsion/memberapi/MemberCheckResult;"
private const val MEMBER_INFO = "Lcom/transsion/memberapi/MemberInfo;"
private const val MEMBER_BRIEF_INFO = "Lcom/transsion/member/bean/MemberBriefInfo;"
private const val PREMIUM_ACCESS = "Lcom/transsion/memberapi/PremiumV2CheckAccessDto;"
private const val MEMBER_RESOLUTION = "Lcom/transsion/baselib/db/member/MemberResolutionBean;"
private const val OBSERVE_LOGIN_ACTION = "Lcom/transsion/member/ObserveLoginAction;"
private const val SHOW_MEMBER_LOGIN_DIALOG = "b"
private const val BOTTOM_TAB_TYPE = "Lcom/transsion/home/enum/BottomTabType;"
private const val DOWNLOAD_RESOLUTION_ITEM = "Lcom/transsion/moviedetailapi/bean/DownloadResolutionItem;"

private val MEMBER_CHECK_FLAGS = listOf("isPassed", "getVipEnable", "getVipPayEnable")

private const val PREMIUM_TAB_VALUE = "BT_PREMIUM"
private const val PREMIUM_TAB_ENUM_NAME = "PREMIUM"

private val REQUIRE_MEMBER_TYPE_HOLDERS = listOf(
    "Lcom/transsion/baselib/db/download/DownloadBean;",
    "Lcom/transsion/baselib/db/download/VipInfo;",
    "Lcom/transsion/moviedetailapi/DownloadItem;",
    "Lcom/transsion/shorttv/bean/DownloadItem;",
    "Lcom/transsion/shorttv_pugc/bean/DownloadItem;",
)

private val NEED_PAID_HOLDERS = listOf(
    "Lcom/transsion/shorttv/bean/ShortTVItem;",
    "Lcom/transsion/shorttv/bean/Subject;",
)

private class MemberProviderNames(
    val payMemberEnabledFlag: String,
    val skipAdFlag: String,
    val memberEnabledFlag: String,
    val showMembershipOffer: String,
    val memberIsActive: String,
)

private class PremiumProviderNames(
    val freeDownloadCount: String,
    val maxResolution: String,
    val freePlayQuotas: List<String>,
    val adUnlockCounts: List<String>,
    val resolutionsPerDownload: String,
    val memberIsActive: String,
    val vipLevelChecks: List<String>,
    val daysLeft: String,
)

private class PremiumNames(
    val memberProvider: MemberProviderNames,
    val premiumProvider: PremiumProviderNames,
    val memberLoginHelper: String,
    val speedUpOffer: String,
    val showSpeedUpOffer: String,
    val onLogout: String,
)

private val PREMIUM_NAMES = mapOf(
    MOVIEBOX_4_0_03 to PremiumNames(
        memberProvider = MemberProviderNames(
            payMemberEnabledFlag = "f",
            skipAdFlag = "g",
            memberEnabledFlag = "A",
            showMembershipOffer = "w",
            memberIsActive = "c",
        ),
        premiumProvider = PremiumProviderNames(
            freeDownloadCount = "g",
            maxResolution = "z",
            freePlayQuotas = listOf("m", "y", "r", "D"),
            adUnlockCounts = listOf("l", "v", "s"),
            resolutionsPerDownload = "O",
            memberIsActive = "c",
            vipLevelChecks = listOf("A", "i"),
            daysLeft = "o",
        ),
        memberLoginHelper = "Lgy/a;",
        speedUpOffer = "Lcom/transsion/player/longvideo/helper/w;",
        showSpeedUpOffer = "f",
        onLogout = "onLogout",
    ),
)

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks premium, unlimited playback time, unlimited downloads, every resolution " +
        "and the Laboratory menu, and removes membership offers. Adds settings for how many " +
        "videos download at once and how fast each one loads.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(unlockPremiumPatch)

        resourceFile(PREMIUM_MARKER_ASSET, copy = false).writeText(PREMIUM_MARKER_CONTENT)

        val names = PREMIUM_NAMES.forPatchedVersion()
        val member = names.memberProvider
        val premium = names.premiumProvider

        editIjiamiPayload {
            MEMBER_CHECK_FLAGS.forEach { method(MEMBER_CHECK_RESULT, it).returnBoxed(true) }

            listOf(MEMBER_INFO, MEMBER_BRIEF_INFO).forEach {
                method(it, "isActive").returnEarly(true)
                method(it, "getMemberType").returnEarly(PREMIUM_MEMBER_TYPE)
            }

            listOf(member.payMemberEnabledFlag, member.skipAdFlag, member.memberEnabledFlag, member.memberIsActive)
                .forEach { method(MEMBER_PROVIDER, it).returnEarly(true) }
            method(MEMBER_PROVIDER, member.showMembershipOffer).returnEarly()
            methodWithString(BOTTOM_TAB_TYPE, PREMIUM_TAB_VALUE).replaceString(PREMIUM_TAB_VALUE, PREMIUM_TAB_ENUM_NAME)

            (premium.vipLevelChecks + premium.memberIsActive).forEach { method(PREMIUM_PROVIDER, it).returnEarly(true) }
            method(PREMIUM_PROVIDER, premium.freeDownloadCount).returnEarly(UNLIMITED)
            method(PREMIUM_PROVIDER, premium.maxResolution).returnEarly(UNLIMITED)
            premium.freePlayQuotas.forEach { method(PREMIUM_PROVIDER, it).returnEarly(UNLIMITED) }
            premium.adUnlockCounts.forEach { method(PREMIUM_PROVIDER, it).returnEarly(NO_AD_UNLOCKS) }
            method(PREMIUM_PROVIDER, premium.resolutionsPerDownload).returnEarly(DOWNLOAD_RESOLUTIONS)
            method(PREMIUM_PROVIDER, premium.daysLeft).returnBoxed(DAYS_LEFT)
            method(PREMIUM_ACCESS, "getHasAccess").returnBoxed(true)

            method(MEMBER_RESOLUTION, "isUnlock").returnBoxed(true)
            method(MEMBER_RESOLUTION, "getVipResolutionTip").returnBoxed(false)
            method(OBSERVE_LOGIN_ACTION, names.onLogout).returnEarly()
            method(names.memberLoginHelper, SHOW_MEMBER_LOGIN_DIALOG).returnEarly(false)
            method(names.speedUpOffer, names.showSpeedUpOffer).returnEarly()

            REQUIRE_MEMBER_TYPE_HOLDERS.forEach { method(it, "getRequireMemberType").returnNull() }
            method(DOWNLOAD_RESOLUTION_ITEM, "getRequireMemberType").returnEarly(FREE)
            NEED_PAID_HOLDERS.forEach { method(it, "getNeedPaid").returnEarly(FREE) }
        }
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wordmachine.misc.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object HideAdsFingerprint : Fingerprint(
    definingClass = "Lcom/uluza/wordmachine/android/common/SharedPrefs;",
    name = "getHideAds",
    returnType = "Z",
    parameters = emptyList(),
)

internal object LoadRewardedAdFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(string("ca-app-pub-5800092017827254/8542427005")),
)

internal val setGhostTeaserLayout = methodCall(name = "setContentView")

internal val loadRewardedAd = methodCall(reference = { LoadRewardedAdFingerprint.originalMethod })

internal val disableWatchButton = methodCall(name = "setEnabled")

internal val greyWatchButton = methodCall(name = "setBackgroundTintList")

internal val showVideoStatus = methodCall(name = "setVisibility")

internal object CreateGhostTeaserFingerprint : Fingerprint(
    definingClass = "Lcom/uluza/wordmachine/android/activities/GhostTeaserActivity;",
    name = "onCreate",
    filters = listOf(
        setGhostTeaserLayout,
        loadRewardedAd,
        resourceLiteral(ResourceType.ID, "btnWatchVideo"),
        disableWatchButton,
        greyWatchButton,
        resourceLiteral(ResourceType.ID, "txtVideoInfo"),
        showVideoStatus,
    ),
)

internal val skipWithoutAd = opcode(Opcode.IF_EQZ, location = MatchAfterImmediately())

internal val createAdListener =
    methodCall(definingClass = { CloseRewardedAdFingerprint.classDef.type }, name = "<init>")

internal val readAdCallbacks = opcode(Opcode.IGET_OBJECT, location = MatchAfterImmediately())

internal val setAdListener = opcode(Opcode.IPUT_OBJECT, location = MatchAfterImmediately())

internal val createRewardCallback = methodCall(name = "<init>")

internal val showRewardedAd = methodCall(
    parameters = listOf("Landroid/app/Activity;", "L"),
    returnType = "V",
    location = MatchAfterImmediately(),
)

internal object WatchVideoClickFingerprint : Fingerprint(
    name = "onClick",
    filters = listOf(
        opcode(Opcode.SGET_OBJECT),
        skipWithoutAd,
        createAdListener,
        readAdCallbacks,
        setAdListener,
        createRewardCallback,
        showRewardedAd,
    ),
)

internal object EarnGhostRewardFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(string("RewardedAds"), string("User earned reward")),
)

internal object CloseRewardedAdFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.SPUT_OBJECT),
        methodCall(definingClass = "Ljava/lang/ref/Reference;", name = "get"),
        methodCall(name = "runOnUiThread"),
    ),
)

internal object CreateMarketFingerprint : Fingerprint(
    definingClass = "Lcom/uluza/wordmachine/android/activities/MarketActivity;",
    name = "onCreate",
    filters = listOf(resourceLiteral(ResourceType.STRING, "mrkt_windowtitle")),
)

internal object RequestReviewFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("Review prompt requested"), methodCall(name = "requestReviewFlow")),
    custom = { method, _ -> method.implementation?.instructions?.none { it.opcode == Opcode.INVOKE_SUPER } == true },
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.brainout.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess

internal const val AD_CLASS = "Lcom/eyewind/sdkx/Ad;"
internal const val AD_RESULT_CLASS = "Lcom/eyewind/sdkx/AdResult;"
internal const val AD_TYPE_CLASS = "Lcom/eyewind/sdkx/AdType;"
internal const val ADS_CLASS = "Lcom/eyewind/ads/Ads;"
internal const val AD_LISTENER_CLASS = "Lcom/eyewind/ads/PlaceHolderAdListener;"
internal const val AD_REVENUE_CLASS = "Lcom/eyewind/sdkx/AdRevenue;"
internal const val FUNCTION_CLASS = "Lkotlin/jvm/functions/Function1;"

internal object ShowAdFingerprint : Fingerprint(
    definingClass = ADS_CLASS,
    name = "showAd",
    returnType = "V",
    parameters = listOf(AD_TYPE_CLASS, FUNCTION_CLASS),
    filters = listOf(
        fieldAccess(
            definingClass = AD_RESULT_CLASS,
            name = "FAIL",
            type = AD_RESULT_CLASS,
        ),
    ),
)

internal object AdConstructorFingerprint : Fingerprint(
    definingClass = AD_CLASS,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        AD_TYPE_CLASS,
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        AD_REVENUE_CLASS,
        "Ljava/lang/Object;",
    ),
)

internal object RewardListenerFingerprint : Fingerprint(
    definingClass = AD_LISTENER_CLASS,
    name = "onAdRewarded",
    returnType = "V",
    parameters = listOf(AD_CLASS),
)

internal object CloseListenerFingerprint : Fingerprint(
    definingClass = AD_LISTENER_CLASS,
    name = "onAdClosed",
    returnType = "V",
    parameters = listOf(AD_CLASS),
)

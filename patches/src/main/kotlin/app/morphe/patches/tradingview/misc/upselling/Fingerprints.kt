/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.upselling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object PaywallEventPushFingerprint : Fingerprint(
    definingClass = "/PaywallServiceImpl;",
    name = "push",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "L", "L", "L"),
)

internal object SupportedPaywallsFingerprint : Fingerprint(
    definingClass = "/PaywallsServiceImpl;",
    name = "getSupportedPaywallsFeatures",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
)

internal object GoProActionDispatchFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/gopro/impl/core/interactor/GoProTypeInteractorImpl;",
    name = "dispatchAction",
    returnType = "V",
    parameters = listOf("Lcom/tradingview/tradingviewapp/gopro/api/model/BaseGoProAction;"),
)

internal object UpgradeButtonParamsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/gopro/impl/upgradebutton/UpgradeParamsInteractorImpl;",
    name = "getParamsFlow",
    parameters = listOf("Lcom/tradingview/tradingviewapp/gopro/api/view/upgradebutton/HostScreen;"),
)

internal object PaywallStoreStateFlowFingerprint : Fingerprint(
    definingClass = "/PaywallStoreImpl;",
    name = "<init>",
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Ljava/lang/Object;"), returnType = "L"),
    ),
)

internal object MenuBannerSelectionFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/gopro/impl/profilebanner/GoProProfileBannerInteractorImpl;",
    name = "selectBanner",
    returnType = "L",
    parameters = listOf(),
)

internal object MenuBannerContentFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/menu/impl/state/ProfileBannerContentMapper;",
    name = "mapToBannerContentInfo",
)

internal object MenuProfileItemsFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/feature/menu/impl/state/MenuSectionState;",
    name = "profileMenuItems",
    returnType = "Ljava/util/List;",
)

internal object WatchlistBannerUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/watchlist/impl/module/symbols/service/WatchlistBannerServiceImpl;",
    name = "updateBanner",
)

internal object FullscreenSalePromoFingerprint : Fingerprint(
    definingClass = "Lcom/tradingview/tradingviewapp/gopro/impl/promo/ForcePromoInteractorImpl;",
    name = "getForcePromoRoundOrNull",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
)

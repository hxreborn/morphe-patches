/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.misc.upselling

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.addInstructionsWhenSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val HIDE_UPGRADE_PROMOTIONS_KEY = "hide_upgrade_promotions"
private const val BANNER_MODEL_PACKAGE = "Lcom/tradingview/tradingviewapp/feature/banner/api/model"
private const val PAYMENT_ERROR_BANNER = "$BANNER_MODEL_PACKAGE/ProfileBanner\$PaymentErrorBanner;"
private const val GO_PRO_WATCHLIST_BANNER = "$BANNER_MODEL_PACKAGE/GoProWatchlistBanner;"
private const val BLACK_FRIDAY_TEASER_BANNER = "$BANNER_MODEL_PACKAGE/WatchlistBanner\$BlackFridayTeaserHeader;"
private const val REFER_FRIEND_ITEM = "Lcom/tradingview/tradingviewapp/feature/menu/impl/state/MenuItem\$ReferFriend;"
private const val PLAN_LIMIT_NOTICE_CLASS = "Lapp/hxreborn/extension/tradingview/upselling/PlanLimitNotice;"
private const val PAYWALL_CLASS_PREFIX = "Lcom/tradingview/paywalls/api/model/Paywall\$"
private const val ALERT_LIMIT_NOTICE = "You've reached your plan's alert limit"
private const val DEFAULT_NOTICE = "Your plan doesn't include this"
private val NOTICES_BY_PAYWALL = mapOf(
    "MultipleWatchlists" to "Your plan doesn't include more watchlists",
    "SymbolLimitReached" to "You've reached your plan's symbol limit for a watchlist",
    "MulticolorFlaggedSymbols" to "Your plan doesn't include more flag colors",
    "SavingChartLayouts" to "Your plan doesn't include more saved layouts",
    "ServerSideAlerts" to ALERT_LIMIT_NOTICE,
    "PrimitiveAlerts" to ALERT_LIMIT_NOTICE,
    "ComplexAlerts" to ALERT_LIMIT_NOTICE,
    "MaxActiveWatchlistAlertsCountExceeded" to ALERT_LIMIT_NOTICE,
    "MaxOverallWatchlistAlertsCountExceeded" to ALERT_LIMIT_NOTICE,
)
private const val SCRIPT_TIME_LIMIT_PAYWALL = "scriptCalculationTime"
private val PAYWALLS_WITHOUT_NOTICE = listOf("AdsFree", "FastDataFlow", "IdcFreeUser")

@Suppress("unused")
val hideUpgradePromotionsPatch: Patch = patch(
    name = "Hide upgrade promotions",
    description = "Hides the Upgrade button, plan banners, subscription card, full-screen sale offers and paywalls. " +
        "Shows a short message when your plan blocks an action. " +
        "Extra indicators, watchlists, flag colors, alerts, second and tick intervals, " +
        "and intraday replay are not unlocked.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideUpgradePromotions", hideUpgradePromotionsPatch)
        PaywallEventPushFingerprint.method.showPlanLimitNoticeInsteadOfPaywall()
        SupportedPaywallsFingerprint.method.keepScriptTimeLimitPaywallOffChartPage()
        GoProActionDispatchFingerprint.method.addWhenPromotionsHidden("return-void")
        FullscreenSalePromoFingerprint.method.returnNull()
        UpgradeButtonParamsFingerprint.method.returnStateFlowOfNull()
        MenuBannerContentFingerprint.method
            .returnNullUnlessFirstParameterIsInstanceOf(PAYMENT_ERROR_BANNER)
        MenuProfileItemsFingerprint.match().let { match ->
            match.method.returnOnlyReferFriend(match.classDef.type)
        }
        WatchlistBannerUpdateFingerprint.method.nullFirstParameterIfInstanceOf(
            GO_PRO_WATCHLIST_BANNER,
            BLACK_FRIDAY_TEASER_BANNER,
        )
    }
}

private fun MutableMethod.addWhenPromotionsHidden(instructions: String) =
    addInstructionsWhenSwitchOn(HIDE_UPGRADE_PROMOTIONS_KEY, instructions)

private fun MutableMethod.returnNull() = addWhenPromotionsHidden(
    """
        const/4 t0, 0x0
        return-object t0
    """,
)

private fun MutableMethod.showPlanLimitNoticeInsteadOfPaywall() {
    val skipPaywallsWithoutNotice = PAYWALLS_WITHOUT_NOTICE.joinToString("\n") { paywall ->
        "instance-of t0, p1, ${paywallType(paywall)}\nif-nez t0, :skip"
    }
    val selectNotice = NOTICES_BY_PAYWALL.entries.joinToString("\n") { (paywall, notice) ->
        """
            instance-of t0, p1, ${paywallType(paywall)}
            if-eqz t0, :not$paywall
            const-string t0, "$notice"
            goto :show
            :not$paywall
        """
    }
    addWhenPromotionsHidden(
        """
            $skipPaywallsWithoutNotice
            $selectNotice
            const-string t0, "$DEFAULT_NOTICE"
            :show
            invoke-static { t0 }, $PLAN_LIMIT_NOTICE_CLASS->show(Ljava/lang/String;)V
            :skip
            sget-object t0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
            return-object t0
        """,
    )
}

private fun MutableMethod.keepScriptTimeLimitPaywallOffChartPage() {
    val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_OBJECT)
    val listRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA
    addInstructionsWhenSwitchOn(
        HIDE_UPGRADE_PROMOTIONS_KEY,
        """
            const-string t0, "$SCRIPT_TIME_LIMIT_PAYWALL"
            invoke-static { v$listRegister, t0 }, Lkotlin/collections/CollectionsKt;->plus(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;
            move-result-object v$listRegister
        """,
        returnIndex,
    )
}

private fun paywallType(name: String) = classDefBy("$PAYWALL_CLASS_PREFIX$name;").type

private fun MutableMethod.returnStateFlowOfNull() = addWhenPromotionsHidden(
    """
        const/4 t0, 0x0
        invoke-static { t0 }, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;
        move-result-object t0
        return-object t0
    """,
)

private fun MutableMethod.returnNullUnlessFirstParameterIsInstanceOf(type: String) = addWhenPromotionsHidden(
    """
        instance-of t0, p1, $type
        if-nez t0, :host
        const/4 t0, 0x0
        return-object t0
    """,
)

private fun MutableMethod.returnOnlyReferFriend(stateType: String) = addWhenPromotionsHidden(
    """
        iget-object t0, p0, $stateType->referFriend:$REFER_FRIEND_ITEM
        invoke-static { t0 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
        move-result-object t0
        return-object t0
    """,
)

private fun MutableMethod.nullFirstParameterIfInstanceOf(vararg types: String) {
    val clearWhenMatched = types.joinToString("\n") { type -> "instance-of t0, p1, $type\nif-nez t0, :clear" }
    addWhenPromotionsHidden(
        """
            $clearWhenMatched
            goto :host
            :clear
            const/4 p1, 0x0
        """,
    )
}

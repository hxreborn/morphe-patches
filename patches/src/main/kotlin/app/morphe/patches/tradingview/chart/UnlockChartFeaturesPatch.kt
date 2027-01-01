/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.chart

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.tradingviewUnlockChartFeaturesExtensionPatch
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/tradingview/chart/ChartPlanLimits;"

@Suppress("unused")
val unlockChartFeaturesPatch: Patch = patch(
    name = "Unlock chart features",
    description = "Unlocks layouts with up to 8 charts, more than 3 indicators and 30 drawings per chart, bar replay on intraday timeframes and the Renko, Kagi, Point & Figure, Line break, Range, Volume candles and HLC area chart types. Any minute or hour interval works, such as 2 minutes or 7 hours, with most built-in indicators. Alerts, watchlists, profile indicators and second or tick intervals follow your plan. Live charts refresh every second, or at a slower speed you pick in the Patches menu.",
) {
    dependsOn(tradingviewUnlockChartFeaturesExtensionPatch)
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch, startScriptsPatch)
    execute {
        markPatchApplied("unlockChartFeatures", unlockChartFeaturesPatch)
        InitWebViewFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->addPlanLimitsScript(Landroid/webkit/WebView;)V",
        )
        CreateCustomIntervalFingerprint.match().allowMinutesAndHours()
    }
}

private fun Match.allowMinutesAndHours() {
    val (_, planResult, addInterval) = instructionMatches
    val isProUserRegister = planResult.getInstruction<OneRegisterInstruction>().registerA
    val typeRegister = addInterval.getInstruction<FiveRegisterInstruction>().registerE
    val afterResult = planResult.index + 1
    method.addInstructions(
        afterResult,
        """
            sget-object t0, $INTERVAL_TYPE->MINUTES:$INTERVAL_TYPE
            if-eq v$typeRegister, t0, :allow
            sget-object t0, $INTERVAL_TYPE->HOURS:$INTERVAL_TYPE
            if-ne v$typeRegister, t0, :host
            :allow
            const/4 v$isProUserRegister, 0x1
        """,
        ExternalLabel("host", method.getInstruction(afterResult)),
    )
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.todaycards

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.oneweather.misc.settings.ONE_WEATHER_EXTENSION_PACKAGE
import app.morphe.patches.oneweather.misc.settings.markPatchApplied
import app.morphe.patches.oneweather.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TODAY_CARD_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}todaycards/TodayCard;"
private const val TODAY_CARDS_CLASS = "${ONE_WEATHER_EXTENSION_PACKAGE}todaycards/TodayCards;"
private val cardTitles = mapOf(
    "MINUTE_CAST" to "minutely_rain_title",
    "WINTER_CAST" to "snow_forecast",
    "HOURLY_FORECAST" to "hourly_forecast",
    "CURRENT_CONDITION" to "current_details",
    "DAILY_FORECAST" to "daily_forecast",
    "AIR_QUALITY" to "air_quality",
    "ALLERGY_OUTLOOK" to "allergy_outlook",
    "HURRICANE_TRACKER" to "hurricane_tracker",
    "RADAR" to "radar",
    "SUN_MOON" to "sun_and_moon",
    "VIDEOS" to "videos",
)

private fun titleLookup() = cardTitles.entries.joinToString("\n") { (key, title) ->
    """
        const-string v0, "$key"
        invoke-virtual { v0, p0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :after_$title
        const v0, ${resourceId(ResourceType.STRING, title)}
        return v0
        :after_$title
    """
} + """
    const/4 v0, 0x0
    return v0
"""

internal val removeHiddenTodayCardsPatch = patch {
    dependsOn(patchesSettingsPatch)

    execute {
        VisibleTodayCardsFingerprint.match().let { match ->
            val returned = match.instructionMatches.last()
            val cards = "v${returned.getInstruction<OneRegisterInstruction>().registerA}"
            match.method.addInstructionsAtControlFlowLabel(
                returned.index,
                """
                    invoke-static { $cards }, $TODAY_CARDS_CLASS->removeHidden(Ljava/util/Map;)Ljava/util/Map;
                    move-result-object $cards
                """,
            )
        }
    }
}

@Suppress("unused")
val hideTodayCardsPatch: Patch = patch(
    name = "Hide Today cards",
    description = "Hides the weather cards you choose from the Today screen. " +
        "Does nothing until you pick a card in the patches menu.",
) {
    dependsOn(removeHiddenTodayCardsPatch)
    compatibleWith(AppCompatibilities.ONE_WEATHER)

    execute {
        markPatchApplied("hideTodayCards", hideTodayCardsPatch)
        mutableClassDefBy(TODAY_CARD_CLASS).replaceStub("titleResource", 2, titleLookup())
    }
}

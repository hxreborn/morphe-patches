/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy.misc.limits

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.catzy.catzyPatch

private val DAILY_USE_COUNTERS = listOf(
    "blind_box_furniture_count",
    "blind_box_outfit_count",
    "book_answer_count",
    "day_coin_count",
    "feeding_count",
    "furniture_refresh_count",
    "outfit_refresh_count",
    "petting_count",
)

@Suppress("unused")
val removeUsageLimitsPatch = catzyPatch(
    name = "Remove usage limits",
    description = "Removes daily caps on store refreshes, blind boxes, feeding, petting and the Book of Answers. " +
        "Opens the Item Recycling Center every day and shortens pet exploration to three minutes.",
    selection = PatchAvailability.DISABLED,
) {
    DAILY_USE_COUNTERS.forEach { property ->
        dailyUseCounterFingerprint(property).method.returnEarly(0)
    }

    OpeningDayCheckFingerprint.match().let { match ->
        val (_, closedDayBranch) = match.instructionMatches
        match.method.removeInstruction(closedDayBranch.index)
    }

    TravelDurationFingerprint.match().let { match ->
        val (travelReductionMinutes, premiumBranch, fullDuration) = match.instructionMatches
        check(fullDuration.index > travelReductionMinutes.index) {
            "Expected full travel duration after the reduction in ${match.method}"
        }
        match.method.removeInstruction(premiumBranch.index)
    }
}

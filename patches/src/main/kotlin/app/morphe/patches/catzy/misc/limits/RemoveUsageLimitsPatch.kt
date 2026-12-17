/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy.misc.limits

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.catzy.catzyPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val RECYCLE_SHOP_FRAGMENT_CLASS = "Lcom/nieruo/healthapp/ui/fragment/ShopRecycleFragment;"
private const val DAY_OF_WEEK_CLASS = "Lj\$/time/DayOfWeek;"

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

    val openingDayCheck = mutableClassDefBy(RECYCLE_SHOP_FRAGMENT_CLASS).methods.singleOrNull { method ->
        method.implementation != null &&
            method.instructions.any {
                val reference = it.getReference<MethodReference>()
                reference?.definingClass == DAY_OF_WEEK_CLASS && reference.name == "getValue"
            }
    } ?: throw PatchException("No opening day check in $RECYCLE_SHOP_FRAGMENT_CLASS")

    openingDayCheck.removeInstruction(
        openingDayCheck.indexOfFirstInstructionOrThrow { opcode == Opcode.IF_NE },
    )

    TravelDurationFingerprint.match().let { match ->
        val (travelReductionMinutes, premiumBranch, fullDuration) = match.instructionMatches
        check(fullDuration.index > travelReductionMinutes.index) {
            "Expected full travel duration after the reduction in ${match.method}"
        }
        match.method.removeInstruction(premiumBranch.index)
    }
}

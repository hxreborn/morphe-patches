/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy.misc.limits

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchBeforeAnywhere
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val TRAVEL_REDUCTION_MINUTES = 357L
private const val FULL_TRAVEL_DURATION_MILLISECONDS = 21_600_000L

internal fun dailyUseCounterFingerprint(property: String) = Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    strings = listOf(property),
)

internal object OpeningDayCheckFingerprint : Fingerprint(
    definingClass = "Lcom/nieruo/healthapp/ui/fragment/ShopRecycleFragment;",
    filters = listOf(
        methodCall(definingClass = "Lj\$/time/DayOfWeek;", name = "getValue"),
        opcode(Opcode.IF_NE),
    ),
)

internal object TravelDurationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        literal(TRAVEL_REDUCTION_MINUTES),
        opcode(Opcode.IF_EQZ, MatchBeforeAnywhere()),
        literal(FULL_TRAVEL_DURATION_MILLISECONDS),
    ),
)

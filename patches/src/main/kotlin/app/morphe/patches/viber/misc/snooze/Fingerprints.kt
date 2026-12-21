/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.snooze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val SNOOZE_DURATION_MS = 2_592_000_000L

internal object SnoozeConversationFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "J", "Z"),
    filters = listOf(
        literal(SNOOZE_DURATION_MS),
        opcode(Opcode.ADD_LONG_2ADDR, location = MatchAfterImmediately()),
        string("snoozed_conversation_time"),
        string("favourite_conversation"),
    ),
)

internal object SyncedCommunitySnoozeFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(SNOOZE_DURATION_MS),
        opcode(Opcode.ADD_LONG, location = MatchAfterImmediately()),
        string("group_id IN (%s) AND favourite_conversation = -1"),
    ),
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.overpeak.misc.quests

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.ANY_WORD
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.il2cpp.editIl2Cpp
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val DEFAULT_GAIN = "20%"
private val PERCENT_BY_GAIN = listOf(20, 35, 50, 100).associateBy { "$it%" }
private const val PERCENT_DIVISOR = 100

private const val LOAD_GOALS = 0xf9401c08.toInt()
private const val LOAD_GOAL_COUNT = 0xb9401909.toInt()
private const val MULTIPLY_BY_PERCENT = 0x1b0b7d2a
private const val SUBTRACT_ONE_BEFORE_DIVISION = 0x5100054a
private const val DIVIDE_INTO_EXTRA_TICKS = 0x1acb094a
private const val POINT_TO_FIRST_GOAL = 0x91008108.toInt()
private const val LOAD_REQUIRED = 0xb940050b.toInt()
private const val LOAD_DONE = 0xb9400d0c.toInt()
private const val COMPARE_DONE_WITH_REQUIRED = 0x6b0b019f
private const val SKIP_TICK_IF_MET = 0x5400008a
private const val ADD_ONE_TO_DONE = 0x1100058c
private const val STORE_DONE = 0xb9000d0c.toInt()
private const val COUNT_DOWN_EXTRA_TICKS = 0x5100054a
private const val POINT_TO_NEXT_GOAL = 0x91004108.toInt()
private const val COUNT_DOWN_GOALS = 0x51000529

private const val GOALS_LEFT = 9
private const val EXTRA_TICKS_LEFT = 10
private const val SCRATCH = 11

private const val LOOP_INDEX = 8
private const val REFRESH_INDEX = 20
private const val ROUTINE_SIZE = REFRESH_INDEX + 1

private val COUNT_ENDED_QUEST = MaskedPattern(
    "count an ended side quest",
    """
        fe 0f 1d f8
        f6 57 01 a9
        f4 4f 02 a9
        $ANY_WORD
        f3 03 02 2a
        f4 03 01 aa
    """,
)

private val TICK_GOAL_AND_REFRESH = MaskedPattern(
    "tick a goal and refresh the bar",
    """
        69 05 00 11
        21 00 80 52
        09 01 00 b9
        fe 07 43 f8
        ?? ?? ?? 17
    """,
)

private val GOAL_LAYOUT = MaskedPattern(
    "read the required and done counts of a goal",
    """
        08 1c 40 f9
        ?? ?? ?? b4
        0a 0d 40 f9
        5f 05 00 71
        ?? ?? ?? 54
        49 7d aa 0a
        4a 7d 40 92
        08 b1 00 91
        ?? ?? ?? b4
        0b 41 5f b8
        7f 01 01 6b
        ?? ?? ?? 54
        0c 81 5f b8
        0b 01 40 b9
        9f 05 00 71
        8c c5 9f 1a
        7f 01 0c 6b
        ?? ?? ?? 54
        29 05 00 d1
        08 41 00 91
    """,
)

@Suppress("unused")
val fasterSideQuestProgressPatch = patch(
    name = "Faster side quest progress",
    description = "Each side quest fills at least 20% of the bar that unlocks the next story mission. " +
        "Can be set to 35%, 50% or 100%.",
    default = false,
) {
    compatibleWith(AppCompatibilities.OVERPEAK)
    availability(requireArm64StandardInstall)
    dependsOn(removePairipProtectionPatch)

    val sideQuestGain by stringOption(
        key = "sideQuestGain",
        default = DEFAULT_GAIN,
        values = PERCENT_BY_GAIN.keys.associateWith { it },
        title = "Gain per side quest",
        description = "Smallest share of the bar that one side quest fills.",
        required = true,
    ) { it in PERCENT_BY_GAIN }

    execute {
        val percent = PERCENT_BY_GAIN.getValue(sideQuestGain!!)
        editIl2Cpp {
            val chapter = topLevelType("MainQuestProgress")
            val countEndedQuest = instanceMethodOffset(chapter, 2, COUNT_ENDED_QUEST)
            val refreshBranch = patternOffsetInMethod(countEndedQuest, TICK_GOAL_AND_REFRESH) +
                TICK_GOAL_AND_REFRESH.size - Arm64.INSTRUCTION_BYTES
            val refreshBar = Arm64.branchLinkTarget(readInstruction(refreshBranch), refreshBranch)

            val routine = unusedMethodBody(chapter, "AddProgress", ROUTINE_SIZE, parameterCount = 2)
            patternOffsetInMethod(routine, GOAL_LAYOUT)

            writeInstructions(
                routine,
                LOAD_GOALS,
                LOAD_GOAL_COUNT,
                Arm64.moveWideZero(SCRATCH, percent),
                MULTIPLY_BY_PERCENT,
                SUBTRACT_ONE_BEFORE_DIVISION,
                Arm64.moveWideZero(SCRATCH, PERCENT_DIVISOR),
                DIVIDE_INTO_EXTRA_TICKS,
                POINT_TO_FIRST_GOAL,
                Arm64.branchIfZeroW(EXTRA_TICKS_LEFT, REFRESH_INDEX - LOOP_INDEX),
                Arm64.branchIfZeroW(GOALS_LEFT, REFRESH_INDEX - LOOP_INDEX - 1),
                LOAD_REQUIRED,
                LOAD_DONE,
                COMPARE_DONE_WITH_REQUIRED,
                SKIP_TICK_IF_MET,
                ADD_ONE_TO_DONE,
                STORE_DONE,
                COUNT_DOWN_EXTRA_TICKS,
                POINT_TO_NEXT_GOAL,
                COUNT_DOWN_GOALS,
                Arm64.branch(LOOP_INDEX - (REFRESH_INDEX - 1)),
                branch(routine + REFRESH_INDEX * Arm64.INSTRUCTION_BYTES, refreshBar),
            )
            writeInstructions(refreshBranch, branch(refreshBranch, routine))
        }
    }
}

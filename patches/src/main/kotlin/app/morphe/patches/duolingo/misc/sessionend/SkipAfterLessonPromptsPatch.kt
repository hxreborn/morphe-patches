/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.sessionend

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.DUOLINGO_EXTENSION_PACKAGE
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val HOST_SCREENS_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}sessionend/HostScreens;"
private const val SESSION_END_SCREENS_CLASS = "${DUOLINGO_EXTENSION_PACKAGE}sessionend/SessionEndScreens;"
private const val COLLECTION = "Ljava/util/Collection;"
private const val TYPE_CHECK_REGISTERS = 2
private const val RECORD_TIME_REGISTERS = 5

private val AFTER_LESSON_PROMPT_TYPES = listOf(
    "RATING_PRIMER",
    "WORD_OF_MOUTH_SURVEY",
    "DET_AWARENESS_SURVEY",
    "STORIES_SURVEY",
    "MATH_FIRST_LESSON_USER_SURVEY",
    "MATH_VIDEO_USER_SURVEY",
    "ADD_FRIENDS_PROMO",
    "ADD_FRIENDS_FOLLOW_SUGGESTIONS",
    "NATIVE_NOTIFICATION_OPT_IN",
    "NOTIFICATION_OPT_IN",
    "NOTIFICATION_OPT_IN_FRIEND_STREAK",
    "NOTIFICATION_OPT_IN_YEAR_IN_REVIEW",
    "STREAK_SAVER_ALARM_PROMOTION",
    "CALENDAR_EVENT_PROMOTION",
    "WIDGET_PROMO_STREAK_DAY_1_TO_3",
    "REQUIRED_WIDGET_PROMO",
    "WIDGET_PROMO_NOTIFICATION_DISABLED_USER",
    "FOCUS_PROMOTION",
    "CHESS_PROMO_INTERSTITIAL",
)

private val STREAK_AND_LEAGUE_TYPES = listOf(
    "STREAK_HABIT",
    "STREAK_NUDGE",
    "STREAK_FREEZE_STREAK_NUDGE",
    "STREAK_SOCIETY_PROGRESS",
    "FRIENDS_STREAK_STREAK_EXTENSION",
    "LEADERBOARD_DEMO_ZONE",
    "LEADERBOARD_MOVE_UP_PROMPT",
    "LEADERBOARD_PROMO_ZONE",
    "LEADERBOARD_RANK_INCREASE_LARGE",
    "LEADERBOARD_RANK_INCREASE_SMALL",
    "LEADERBOARD_TOP_THREE",
)

private const val WEEKLY_CHEST_TYPE = "PERFECT_WEEK_CHALLENGE_COMPLETE"

@Suppress("unused")
val skipAfterLessonPromptsPatch: Patch = patch(
    name = "Skip after-lesson prompts",
    description = "Skips the screens after a lesson that ask for a rating, a survey, friends, notifications, " +
        "a reminder or a home screen widget, and the promos for other Duolingo features. " +
        "A switch in the patches menu also skips streak and league screens and keeps reward screens.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("skipAfterLessonPrompts", skipAfterLessonPromptsPatch)

        val messageTypeNames = classDefBy(SESSION_END_MESSAGE_TYPE).fields.map { it.name }.toSet()
        val requiredTypes = AFTER_LESSON_PROMPT_TYPES + STREAK_AND_LEAGUE_TYPES + WEEKLY_CHEST_TYPE
        val missingTypes = requiredTypes - messageTypeNames
        if (missingTypes.isNotEmpty()) {
            throw PatchException("Session end message types not found: $missingTypes")
        }

        val (candidateIterator, nextCandidate, typeGetter, typeResult, candidatePut) =
            SessionEndCandidatesFingerprint.instructionMatches
        val typeRegister = typeResult.getInstruction<OneRegisterInstruction>().registerA
        val typeChecks = AFTER_LESSON_PROMPT_TYPES.joinToString("\n") {
            """
                sget-object t0, $SESSION_END_MESSAGE_TYPE->$it:$SESSION_END_MESSAGE_TYPE
                if-eq v$typeRegister, t0, :next_candidate
            """.trimIndent()
        }
        SessionEndCandidatesFingerprint.method.apply {
            addInstructions(
                candidatePut.index,
                """
                    invoke-static { }, $PATCH_SETTINGS_CLASS->areAfterLessonPromptsSkipped()Z
                    move-result t0
                    if-eqz t0, :keep
                    $typeChecks
                """,
                ExternalLabel("keep", getInstruction(candidatePut.index)),
                ExternalLabel("next_candidate", getInstruction(nextCandidate.index)),
            )

            val filter = "$SESSION_END_SCREENS_CLASS->withoutStreakAndLeague($COLLECTION)$COLLECTION"
            val candidates = candidateIterator.getInstruction<FiveRegisterInstruction>().registerC
            addInstructions(
                candidateIterator.index,
                """
                    check-cast v$candidates, $COLLECTION
                    invoke-static { v$candidates }, $filter
                    move-result-object v$candidates
                """,
            )
        }

        StreakStoreConstructorFingerprint.method.apply {
            addInstruction(
                indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
                "invoke-static { p0 }, $SESSION_END_SCREENS_CLASS->onStreakStoreCreated(Ljava/lang/Object;)V",
            )
        }

        replaceHostScreensStubs(typeGetter.methodReference)
    }
}

private fun replaceHostScreensStubs(typeGetter: MethodReference) {
    val streakLength = classDefBy(STREAK_EXTENDED_CLASS).instanceFields.single { it.type == "I" }

    mutableClassDefBy(HOST_SCREENS_CLASS).apply {
        replaceStub("isStreakOrLeague", TYPE_CHECK_REGISTERS, typeCheck(typeGetter, STREAK_AND_LEAGUE_TYPES))
        replaceStub("isWeeklyChest", TYPE_CHECK_REGISTERS, typeCheck(typeGetter, listOf(WEEKLY_CHEST_TYPE)))
        replaceStub(
            "isStreakExtended",
            1,
            """
                instance-of p0, p0, $STREAK_EXTENDED_CLASS
                return p0
            """,
        )
        replaceStub(
            "streakLength",
            1,
            """
                check-cast p0, $STREAK_EXTENDED_CLASS
                iget p0, p0, ${descriptor(streakLength)}
                return p0
            """,
        )
        replaceStub("recordStreakTime", RECORD_TIME_REGISTERS, recordStreakTime())
    }
}

private fun typeCheck(typeGetter: MethodReference, types: List<String>): String {
    val comparisons = types.joinToString("\n") {
        """
            sget-object v0, $SESSION_END_MESSAGE_TYPE->$it:$SESSION_END_MESSAGE_TYPE
            if-eq p0, v0, :found
        """.trimIndent()
    }
    return """
        check-cast p0, ${typeGetter.definingClass}
        invoke-interface { p0 }, ${descriptor(typeGetter)}
        move-result-object p0
        $comparisons
        const/4 v0, 0x0
        return v0
        :found
        const/4 v0, 0x1
        return v0
    """
}

private fun recordStreakTime(): String {
    val (_, updateId, updateConstructor) = RecordStreakTimeFingerprint.instructionMatches
    val (queueField, queueGetter, queueCast, taskId, taskConstructor) =
        StreakStoreUpdateFingerprint.instructionMatches
    val update = updateConstructor.methodReference
    val task = taskConstructor.methodReference
    val queue = queueCast.getInstruction<ReferenceInstruction>().getReference<TypeReference>()!!.type
    val taskType = StreakStoreUpdateFingerprint.originalMethod.implementation!!.instructions
        .mapNotNull { it.getReference<MethodReference>() }
        .single { it.definingClass == queue }.parameterTypes.last().toString()
    val enqueue = classDefBy(queue).methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(taskType)
    }
    return """
        check-cast p0, ${StreakStoreConstructorFingerprint.originalClassDef.type}
        invoke-static { }, Ljava/time/LocalDateTime;->now()Ljava/time/LocalDateTime;
        move-result-object v1
        const/4 v2, 0x0
        new-instance v0, ${update.definingClass}
        const/16 v3, ${updateId.getInstruction<NarrowLiteralInstruction>().narrowLiteral}
        invoke-direct { v0, v1, v2, v3 }, ${descriptor(update)}
        new-instance v1, ${task.definingClass}
        const/16 v3, ${taskId.getInstruction<NarrowLiteralInstruction>().narrowLiteral}
        invoke-direct { v1, p0, v0, v2, v3 }, ${descriptor(task)}
        iget-object v0, p0, ${descriptor(queueField.fieldReference)}
        invoke-interface { v0 }, ${descriptor(queueGetter.methodReference)}
        move-result-object v0
        check-cast v0, $queue
        invoke-virtual { v0, v1 }, ${descriptor(enqueue)}
        return-void
    """
}

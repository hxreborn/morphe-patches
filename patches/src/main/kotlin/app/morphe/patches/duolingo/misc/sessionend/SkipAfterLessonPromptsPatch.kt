/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.sessionend

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.duolingo.misc.settings.PATCH_SETTINGS_CLASS
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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

@Suppress("unused")
val skipAfterLessonPromptsPatch: Patch = patch(
    name = "Skip after-lesson prompts",
    description = "Skips the screens after a lesson that ask for a rating, a survey, friends, notifications, " +
        "a reminder or a home screen widget, and the promos for other Duolingo features. " +
        "XP, streak, quest, league and reward screens are unchanged.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("skipAfterLessonPrompts", skipAfterLessonPromptsPatch)

        val messageTypeNames = classDefBy(SESSION_END_MESSAGE_TYPE).fields.map { it.name }.toSet()
        val missingTypes = AFTER_LESSON_PROMPT_TYPES - messageTypeNames
        if (missingTypes.isNotEmpty()) {
            throw PatchException("Session end message types not found: $missingTypes")
        }

        val (nextCandidate, _, typeResult, candidatePut) = SessionEndCandidatesFingerprint.instructionMatches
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
        }
    }
}

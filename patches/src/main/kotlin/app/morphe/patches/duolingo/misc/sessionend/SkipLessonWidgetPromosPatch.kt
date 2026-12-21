/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.sessionend

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val WIDGET_PROMO_MESSAGE_TYPES = listOf(
    "WIDGET_PROMO_STREAK_DAY_1_TO_3",
    "REQUIRED_WIDGET_PROMO",
    "WIDGET_VALUE_PROMO",
    "WIDGET_PROMO_NOTIFICATION_DISABLED_USER",
)

@Suppress("unused")
val skipLessonWidgetPromosPatch: Patch = patch(
    name = "Skip lesson widget promos",
    description = "After a lesson, skips the screens that ask you to add a Duolingo widget to your home screen. " +
        "XP, streak, streak goal and lesson complete screens are unchanged.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(disableLoginIntegrityPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("skipLessonWidgetPromos", skipLessonWidgetPromosPatch)

        val responseType = SessionEndMessagesResponseToStringFingerprint.classDef.type
        val messageType = SessionEndMessageGetTypeFingerprint.classDef.type
        val messageTypeNames = classDefBy(SESSION_END_MESSAGE_TYPE).fields.map { it.name }.toSet()
        val missingTypes = WIDGET_PROMO_MESSAGE_TYPES - messageTypeNames
        if (missingTypes.isNotEmpty()) throw PatchException("Session end message types not found: $missingTypes")

        val match = sessionEndMessagesResponseConstructorFingerprint(responseType).match()
        val method = match.method
        val constructorIndex = match.instructionMatches.single().index
        val constructor = method.getInstruction<FiveRegisterInstruction>(constructorIndex)
        val constructorReference = (constructor as ReferenceInstruction).reference
        if (constructor.registerCount != 4) {
            throw PatchException("Unexpected $responseType constructor call in ${method.definingClass}")
        }
        val (response, firstString, secondString, messages) =
            listOf(constructor.registerC, constructor.registerD, constructor.registerE, constructor.registerF)
        val typeChecks = WIDGET_PROMO_MESSAGE_TYPES.joinToString("\n") {
            """
                sget-object t2, $SESSION_END_MESSAGE_TYPE->$it:$SESSION_END_MESSAGE_TYPE
                if-eq t1, t2, :hidden
            """.trimIndent()
        }
        method.addInstructionsWithLabels(
            constructorIndex + 1,
            """
                new-instance t0, Ljava/util/ArrayList;
                invoke-direct { t0, v$messages }, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V
                invoke-virtual { t0 }, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
                move-result-object v$response
                :next
                invoke-interface { v$response }, Ljava/util/Iterator;->hasNext()Z
                move-result t1
                if-eqz t1, :done
                invoke-interface { v$response }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object t1
                check-cast t1, $messageType
                invoke-interface { t1 }, $messageType->getType()$SESSION_END_MESSAGE_TYPE
                move-result-object t1
                $typeChecks
                goto :next
                :hidden
                invoke-interface { v$response }, Ljava/util/Iterator;->remove()V
                goto :next
                :done
                new-instance v$response, $responseType
                invoke-direct { v$response, v$firstString, v$secondString, t0 }, $constructorReference
            """,
        )
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quitzilla.misc.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val ONBOARDING_ACTIVITY = "Lcom/despdev/quitzilla/onboarding/ActivityOnboarding;"
private const val ONBOARDING_ACTIVITY_INNER_CLASS = "Lcom/despdev/quitzilla/onboarding/ActivityOnboarding$"
private const val PREMIUM_ACTIVITY_COMPANION = "Lcom/despdev/quitzilla/premium/ActivityPremium$"

private val daysToMillis = methodCall(definingClass = "Ljava/util/concurrent/TimeUnit;", name = "toMillis")

private object RatingPreferencesFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("apprater"),
)

internal object RatingCardDueFingerprint : Fingerprint(
    classFingerprint = RatingPreferencesFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(literal(3L), daysToMillis),
)

internal object StoreReviewDueFingerprint : Fingerprint(
    classFingerprint = RatingPreferencesFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(literal(5L), daysToMillis, daysToMillis),
)

internal object OnboardingNextStepFingerprint : Fingerprint(
    definingClass = ONBOARDING_ACTIVITY,
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IF_NE),
        fieldAccess(definingClass = "this", type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        newInstance(ONBOARDING_ACTIVITY_INNER_CLASS),
    ),
)

internal object NotificationStepDoneFingerprint : Fingerprint(
    definingClass = ONBOARDING_ACTIVITY,
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("notification_permission"),
        methodCall(returnType = "V", parameters = emptyList(), location = MatchAfterWithin(4)),
    ),
)

internal object OnboardingFinishFingerprint : Fingerprint(
    definingClass = ONBOARDING_ACTIVITY_INNER_CLASS,
    name = "invokeSuspend",
    filters = listOf(methodCall(definingClass = PREMIUM_ACTIVITY_COMPANION, returnType = "V")),
)

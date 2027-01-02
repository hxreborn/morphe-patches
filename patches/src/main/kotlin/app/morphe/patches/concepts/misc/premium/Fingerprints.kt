/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.concepts.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object SubscriberFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        opcode(Opcode.IF_EQZ),
        fieldAccess(
            definingClass = "Lcom/tophatch/concepts/store/Subscriber\$Trial;",
            name = "INSTANCE",
            opcode = Opcode.SGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object TrialOfferFingerprint : Fingerprint(
    definingClass = "Lcom/tophatch/concepts/interstitial/model/InterstitialRules;",
    name = "shouldShowReverseTrialStart",
    returnType = "Z",
    parameters = emptyList(),
)

internal object RatingPromptDisabledFingerprint : Fingerprint(
    definingClass = "Lcom/tophatch/concepts/common/UserRating;",
    name = "promptDisabled",
    returnType = "Z",
    parameters = emptyList(),
)

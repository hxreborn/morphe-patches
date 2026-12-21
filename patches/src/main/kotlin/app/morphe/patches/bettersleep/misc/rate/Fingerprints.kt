/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bettersleep.misc.rate

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val REVIEW_PENDING_KEY = "ReviewPendingKey"

internal object OpenPendingReviewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("isFromLaunch", "soundContentId", "reviewType"),
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "startActivityForResult"),
    ),
)

internal object ContentRatingOnCreateFingerprint : Fingerprint(
    definingClass = "Lipnossoft/rma/free/rating/ContentRatingActivity;",
    name = "onCreate",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Ljava/lang/Object;"),
        methodCall(name = "getValue", returnType = "Ljava/lang/Object;", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.CHECK_CAST, MatchAfterImmediately()),
        string(REVIEW_PENDING_KEY, location = MatchAfterImmediately()),
        methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "V", location = MatchAfterImmediately()),
    ),
)

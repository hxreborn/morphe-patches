/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.sessionend

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val SESSION_END_MESSAGE_TYPE = "Lcom/duolingo/core/sessionend/api/SessionEndMessageType;"
private const val CANDIDATE_LOOP_HEAD_WINDOW = 7

internal object SessionEndCandidatesFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "Ljava/util/Iterator;", name = "hasNext"),
        methodCall(
            name = "getType",
            parameters = listOf(),
            returnType = SESSION_END_MESSAGE_TYPE,
            location = MatchAfterWithin(CANDIDATE_LOOP_HEAD_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/Map;", name = "put", location = MatchAfterImmediately()),
        methodCall(
            definingClass = "Lcom/duolingo/core/networking/offline/NetworkStatusRepository;",
            name = "isOnline",
        ),
    ),
)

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
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal const val SESSION_END_MESSAGE_TYPE = "Lcom/duolingo/core/sessionend/api/SessionEndMessageType;"
internal const val STREAK_EXTENDED_CLASS = "Lcom/duolingo/feature/streakincreased/api/StreakExtended;"
private const val CANDIDATE_LOOP_HEAD_WINDOW = 7
private const val QUEUED_UPDATE_WINDOW = 4

internal object SessionEndCandidatesFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Iterable;", name = "iterator"),
        methodCall(
            definingClass = "Ljava/util/Iterator;",
            name = "hasNext",
            location = MatchAfterWithin(CANDIDATE_LOOP_HEAD_WINDOW),
        ),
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

internal object StreakPreferencesFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("streak_extension_map"),
)

internal object StreakPreferencesProviderFingerprint : Fingerprint(
    parameters = listOf("Lcom/duolingo/core/data/model/UserId;"),
    custom = { method, _ -> method.returnType == StreakPreferencesFingerprint.originalClassDef.type },
)

internal object StreakStoreConstructorFingerprint : Fingerprint(
    name = "<init>",
    custom = { method, _ ->
        StreakPreferencesProviderFingerprint.originalClassDef.type in method.parameterTypes.map(CharSequence::toString)
    },
)

internal object StreakStoreUpdateFingerprint : Fingerprint(
    classFingerprint = StreakStoreConstructorFingerprint,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        methodCall(name = "getValue", parameters = listOf(), location = MatchAfterImmediately()),
        checkCast("L", location = MatchAfterWithin(2)),
        opcode(Opcode.CONST_16, MatchAfterWithin(QUEUED_UPDATE_WINDOW)),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", location = MatchAfterImmediately()),
    ),
    custom = { method, _ ->
        method.parameterTypes.first().toString() in RecordStreakTimeFingerprint.originalClassDef.interfaces
    },
)

internal object RecordStreakTimeFingerprint : Fingerprint(
    returnType = "L",
    filters = listOf(
        checkCast("Ljava/time/LocalDateTime;"),
        opcode(Opcode.CONST_16, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_DIRECT, name = "<init>", location = MatchAfterImmediately()),
        opcode(Opcode.IPUT_OBJECT, MatchAfterImmediately()),
    ),
)

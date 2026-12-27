/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.businessmute

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object BusinessChatInfoSectionsFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Lkotlin/collections/MapsKt;", name = "emptyMap"),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Lkotlin/enums/EnumEntries;"),
        methodCall(definingClass = "Ljava/util/List;", name = "contains"),
        methodCall(definingClass = "Ljava/util/Map;", name = "put"),
    ),
)

private const val LONG_SPARSE_SET = "Lcom/viber/voip/core/collection/LongSparseSet;"

internal object BusinessChatHeaderTapFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = LONG_SPARSE_SET),
        methodCall(definingClass = LONG_SPARSE_SET, name = "contains", location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/Map;", name = "isEmpty"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        string("Chat Header"),
    ),
)

internal const val CONVERSATION_ENTITY = "Lcom/viber/voip/feature/model/main/conversation/ConversationEntity;"

internal object ServerMuteListFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/util/ArrayList;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
    filters = listOf(
        string("Collection contains no element matching the predicate."),
        methodCall(definingClass = CONVERSATION_ENTITY, name = "getNotificationStatusUnit"),
        methodCall(parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

private const val CHAT_LIST_ENTITY =
    "Lcom/viber/voip/feature/model/main/fetcher/conversation/ConversationAggregatedFetcherEntity;"

internal object BusinessInboxMuteItemFingerprint : Fingerprint(
    definingClass = "Lcom/viber/voip/services/inbox/screen/a;",
    name = "onCreateContextMenu",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf(CHAT_LIST_ENTITY, "I"),
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        opcode(Opcode.NEW_INSTANCE, location = MatchAfterImmediately()),
    ),
)

internal object ChatListMuteItemFingerprint : Fingerprint(
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf(CHAT_LIST_ENTITY), returnType = "I"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        resourceLiteral(ResourceType.ID, "menu_notifications"),
    ),
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.publicvideos.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val ENUM_CLASS = "Ljava/lang/Enum;"
private const val ENUM_CONSTRUCTOR_WINDOW = 2
private const val APPENDED_PROPERTY_WINDOW = 3
private const val DEFAULT_CONSTRUCTOR_MARKER = "Lkotlin/jvm/internal/DefaultConstructorMarker;"

internal object FeedStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string(", topicChips="),
        string(", selectedTopicInternalId=", location = MatchAfterWithin(APPENDED_PROPERTY_WINDOW)),
        string(", cardList="),
    ),
    strings = listOf("VideoFeedViewState(loading="),
)

internal object FeedStateConstructorFingerprint : Fingerprint(
    classFingerprint = FeedStateToStringFingerprint,
    name = "<init>",
    custom = { method, _ -> method.parameterTypes.lastOrNull() != DEFAULT_CONSTRUCTOR_MARKER },
)

internal object FeedCardModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string(", cardType="),
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(APPENDED_PROPERTY_WINDOW)),
    ),
    strings = listOf("FeedItemUiModel(id="),
)

internal fun feedCardTypeConstantFingerprint(cardTypeClass: String, constantName: String) = Fingerprint(
    definingClass = cardTypeClass,
    name = "<clinit>",
    filters = listOf(
        string(constantName),
        methodCall(
            definingClass = ENUM_CLASS,
            name = "<init>",
            location = MatchAfterWithin(ENUM_CONSTRUCTOR_WINDOW),
        ),
        fieldAccess(opcode = Opcode.SPUT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal fun toImmutableListFingerprint(listType: String) = Fingerprint(
    isStatic = true,
    returnType = listType,
    parameters = listOf("Ljava/lang/Iterable;"),
    filters = listOf(checkCast(listType)),
)

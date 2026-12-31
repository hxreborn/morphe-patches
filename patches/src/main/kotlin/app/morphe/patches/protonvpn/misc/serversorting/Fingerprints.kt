/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.serversorting

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val LIST_GROUP_KEY = -0x5d81bc5d

internal object ServerItemToStringFingerprint : ToStringFingerprint("Server(countryId=")

internal object HeaderToStringFingerprint : ToStringFingerprint("Header(labelRes=")

internal object FilterButtonToStringFingerprint : ToStringFingerprint("FilterButton(filter=")

internal val serverItemType
    get() = ServerItemToStringFingerprint.originalClassDef.type

internal val searchMatchType
    get() = serverItemFingerprint().originalMethod.parameterTypes.last().toString()

private val headerType
    get() = HeaderToStringFingerprint.originalClassDef.type

internal fun serverItemFingerprint() = Fingerprint(
    returnType = serverItemType,
    parameters = listOf(SERVER, "L"),
    filters = listOf(
        newInstance(serverItemType),
        opcode(Opcode.RETURN_OBJECT),
    ),
)

internal fun countryItemFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/String;", searchMatchType),
    returnType = "L",
)

internal fun cityItemFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf(
        "Lcom/protonvpn/android/redesign/countries/TranslationsData;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        searchMatchType,
    ),
    returnType = "L",
)

internal fun headerRowFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(headerType, "L", "L", "L", "I"),
    filters = listOf(
        opcode(Opcode.SGET_OBJECT),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "F", "F", "F", "F", "I"),
            returnType = "L",
            location = MatchAfterWithin(4),
        ),
    ),
)

internal fun listItemFingerprint() = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        instanceOf(headerType),
        methodCall(headerRowFingerprint().originalMethod, MatchAfterWithin(10)),
    ),
)

internal object ServerGroupItemsListFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/List;", "L", "L", "L", "L", "L", "F", "L", "I", "I"),
    filters = listOf(
        opcode(Opcode.MOVE_OBJECT_FROM16),
        literal(LIST_GROUP_KEY),
        opcode(Opcode.MOVE_OBJECT),
        opcode(Opcode.MOVE, MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun rowCaptionFingerprint() = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        instanceOf(serverItemType),
        instanceOf(serverItemType),
        opcode(Opcode.INSTANCE_OF, MatchAfterWithin(8)),
        opcode(Opcode.IF_NEZ, MatchAfterWithin(8)),
    ),
)

internal fun filterButtonsRowFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "L", "L", "Ljava/util/List;"),
    filters = listOf(
        checkCast(FilterButtonToStringFingerprint.originalClassDef.type),
        fieldAccess(opcode = Opcode.IGET_BOOLEAN, type = "Z", location = MatchAfterImmediately()),
    ),
)

internal fun scrollInProgressFingerprint() = Fingerprint(
    definingClass = ServerGroupItemsListFingerprint.originalMethod.parameterTypes[2].toString(),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "Z",
            location = MatchAfterImmediately(),
        ),
    ),
)

private object OpenListPropertyFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("subScreenSaveState")),
)

internal object OpenListSetterFingerprint : Fingerprint(
    classFingerprint = OpenListPropertyFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        opcode(Opcode.SGET_OBJECT),
        literal(1),
        opcode(Opcode.AGET_OBJECT),
        opcode(Opcode.IGET_OBJECT),
        opcode(Opcode.INVOKE_VIRTUAL),
    ),
)

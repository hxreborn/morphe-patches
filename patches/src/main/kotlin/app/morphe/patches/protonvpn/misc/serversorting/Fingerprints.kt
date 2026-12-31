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
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.anchors.ServerGroupToStringFingerprint
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import app.morphe.patches.protonvpn.misc.restrictions.SERVER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LIST_GROUP_KEY = -0x5d81bc5d
private val TEXT_PARAMETERS = listOf(
    "Ljava/lang/String;", "L", "J", "J", "J", "L", "J", "I", "Z", "I", "I", "L", "L", "I", "I", "I",
)
private val LOAD_PARAMETERS = listOf("I", "I", "L", "L")
private val PERCENT_PARAMETERS = listOf("I", "F", "L", "L", "I", "I")

internal object ServerItemToStringFingerprint : ToStringFingerprint("Server(countryId=")

internal object HeaderToStringFingerprint : ToStringFingerprint("Header(labelRes=")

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
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, parameters = TEXT_PARAMETERS, returnType = "V"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(2)),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("I"), returnType = "V", location = MatchAfterWithin(2)),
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

internal fun rowFingerprint() = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        instanceOf(serverItemType),
        methodCall(parameters = listOf("I"), returnType = "V"),
        methodCall(parameters = listOf("Z"), returnType = "V", location = MatchAfterImmediately()),
        methodCall(parameters = listOf("Z"), returnType = "V", location = MatchAfterWithin(3)),
        opcode(Opcode.INSTANCE_OF, MatchAfterImmediately()),
        opcode(Opcode.SGET_OBJECT),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "Z"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
        instanceOf(serverItemType),
    ),
)

private fun composableStart() = arrayOf(
    methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("I"), returnType = "L"),
    methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf("I", "Z"), returnType = "Z"),
)

private fun composableEnd() = methodCall(parameters = emptyList(), returnType = "L")

internal fun featuresAndLoadFingerprint() = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(serverItemType, "L", "Z", "L", "I"),
    filters = listOf(
        *composableStart(),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/Set;"),
        methodCall(parameters = listOf("Ljava/util/Set;", "Z", "L", "I"), returnType = "V", location = MatchAfterWithin(2)),
        fieldAccess(opcode = Opcode.IGET, type = "I", location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = LOAD_PARAMETERS, returnType = "V"),
        composableEnd(),
    ),
)

internal fun loadFingerprint(rowsClass: String) = Fingerprint(
    definingClass = rowsClass,
    returnType = "V",
    parameters = LOAD_PARAMETERS,
    filters = listOf(
        *composableStart(),
        opcode(Opcode.CONST_HIGH16),
        opcode(Opcode.INT_TO_FLOAT),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("F", "L", "L", "I"), returnType = "V"),
        literal(100),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, parameters = PERCENT_PARAMETERS, returnType = "V"),
        resourceLiteral(ResourceType.STRING, "country_filter_server_load_content_description"),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, parameters = PERCENT_PARAMETERS, returnType = "V"),
        composableEnd(),
    ),
)

internal fun loadPercentFingerprint(rowsClass: String) = Fingerprint(
    definingClass = rowsClass,
    returnType = "V",
    parameters = PERCENT_PARAMETERS,
    filters = listOf(
        *composableStart(),
        methodCall(definingClass = "Ljava/lang/Integer;", name = "valueOf"),
        resourceLiteral(ResourceType.STRING, "serverLoad"),
        composableEnd(),
    ),
)

internal fun rowIconFingerprint() = Fingerprint(
    returnType = "V",
    parameters = listOf(ServerGroupToStringFingerprint.originalClassDef.type, "L", "L", "I"),
    filters = listOf(
        resourceLiteral(ResourceType.DRAWABLE, "ic_proton_map_pin"),
        methodCall(parameters = listOf("I", "I", "L"), returnType = "L", location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "Ljava/lang/String;", "L", "J", "L", "I", "I"),
            returnType = "V",
        ),
    ),
)

internal object InfoButtonFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "I", "I"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "Z", "Ljava/lang/String;", "L", "L", "I"),
            returnType = "L",
        ),
        resourceLiteral(ResourceType.STRING, "server_load_title"),
        opcode(Opcode.SGET_OBJECT),
        methodCall(parameters = listOf("L"), returnType = "Ljava/lang/Object;", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(3)),
        opcode(Opcode.SGET_OBJECT, MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "J"),
        methodCall(opcode = Opcode.INVOKE_STATIC_RANGE, parameters = TEXT_PARAMETERS, returnType = "V"),
        opcode(Opcode.CONST),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "F"), returnType = "L"),
    ),
)

internal fun labelBadgeFingerprint(text: MethodReference) = Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L", "J", "J", "L", "I", "I"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "toUpperCase"),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "J", "L"), returnType = "L"),
        methodCall(text),
    ),
)

private object ShapesToStringFingerprint : ToStringFingerprint("ProtonShapes(small=")

internal object ThemeShapesFingerprint : Fingerprint(
    classFingerprint = ShapesToStringFingerprint,
    name = "<init>",
    filters = listOf(methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("F"), returnType = "L")),
)

internal object ServerLoadInfoFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string("ServerLoad")),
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

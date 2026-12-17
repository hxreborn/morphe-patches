/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.filter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val API_PACKAGE = "Lcom/pepper/network/apirepresentation"
internal const val THREAD = "$API_PACKAGE/ThreadApiRepresentation;"
internal const val THREAD_ADDITIONAL_DATA = "$API_PACKAGE/ThreadAdditionalDataApiRepresentation;"
internal const val VIEW_HOLDER = "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;"
private val THREAD_MODEL_LEADING_PARAMETERS = listOf(
    "J",
    "Lcom/pepper/presentation/thread/ThreadType;",
    "Lcom/pepper/presentation/model/SortValue;",
)

internal object ThreadListValidatorFingerprint : Fingerprint(
    definingClass = "$API_PACKAGE/ThreadApiRepresentationKt;",
    name = "isValid",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Ljava/util/List;", THREAD_ADDITIONAL_DATA),
)

internal object ThreadModelConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(fieldAccess(type = "J", opcode = Opcode.IPUT_WIDE)),
    custom = { method, _ -> method.parameterTypes.take(3) == THREAD_MODEL_LEADING_PARAMETERS },
)

internal class ThreadRowModelGetterFingerprint(threadModel: String) : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.ABSTRACT),
    returnType = threadModel,
    parameters = emptyList(),
)

internal class ListAdapterBindFingerprint(rowInterface: String) : Fingerprint(
    name = "onBindViewHolder",
    returnType = "V",
    parameters = listOf(VIEW_HOLDER, "I"),
    filters = listOf(
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
        methodCall(parameters = listOf("I"), returnType = rowInterface),
    ),
)

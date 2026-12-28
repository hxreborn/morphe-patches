/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal val sortOrderRead = fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT)
internal val presentCheck = opcode(Opcode.INSTANCE_OF, location = MatchAfterImmediately())

internal object FeedQueryVariablesFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("weeklyRoundupShareToken"),
        sortOrderRead,
        presentCheck,
        string("sortOrder", location = MatchAfterImmediately()),
    ),
)

internal fun feedQueryConstructorFingerprint(sortOrder: FieldReference) = Fingerprint(
    definingClass = sortOrder.definingClass,
    name = "<init>",
    filters = listOf(fieldAccess(sortOrder, Opcode.IPUT_OBJECT)),
)

internal object FeedSortOrderByNameFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("FOR_YOU", "RECENT_POSTS", "VIDEO_POSTS"),
)

internal object SelectSortOrderFingerprint : Fingerprint(
    definingClass = "Lcom/nextdoor/newsfeed/viewmodels/FeedsViewModel;",
    name = "setSelectedSortOrder-5p2OjPQ",
    filters = listOf(methodCall(parameters = listOf("Ljava/lang/String;"), returnType = "V")),
)

internal object StorePickedSortOrderFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_OBJECT),
        opcode(Opcode.CHECK_CAST),
    ),
)

internal fun sortOrderStoreConstructorFingerprint(defaultSortOrder: FieldReference) = Fingerprint(
    definingClass = defaultSortOrder.definingClass,
    name = "<init>",
    filters = listOf(
        methodCall(parameters = listOf("Ljava/lang/Object;"), opcode = Opcode.INVOKE_STATIC),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        fieldAccess(defaultSortOrder, Opcode.IPUT_OBJECT, MatchAfterImmediately()),
    ),
)

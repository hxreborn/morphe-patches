/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object SubscriptionEntryFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(resourceLiteral(ResourceType.STRING, "presentation_menu_item_title_subscription")),
)

internal object ReportAProblemEntryFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(resourceLiteral(ResourceType.STRING, "drawer_title_bug_report")),
)

internal object UnreadButtonFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        instanceOf("L"),
        checkCast("L"),
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
        string("unreadBg"),
    ),
)

internal val rowGroupStart = methodCall(parameters = listOf("I"), returnType = "V", opcode = Opcode.INVOKE_VIRTUAL)
internal val rowGroupEnd = methodCall(
    parameters = listOf("Z"),
    returnType = "V",
    opcode = Opcode.INVOKE_VIRTUAL,
    location = MatchAfterWithin(2),
)
internal val selectingCheck = opcode(Opcode.IF_EQZ)
internal val senderPictureCall = methodCall(
    parameters = listOf("L", "L", "L", "L", "Z", "F", "F", "L", "L", "I", "I"),
    returnType = "V",
    opcode = Opcode.INVOKE_STATIC_RANGE,
)
internal val textPaddingCall = methodCall(
    parameters = listOf("L", "F", "F", "F", "F", "I"),
    returnType = "L",
    opcode = Opcode.INVOKE_STATIC_RANGE,
)
internal val paddedTextResult = opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())

internal object MailRowFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        rowGroupStart,
        rowGroupEnd,
        selectingCheck,
        instanceOf("L", MatchAfterWithin(2)),
        senderPictureCall,
        textPaddingCall,
        paddedTextResult,
        resourceLiteral(ResourceType.STRING, "mailbox_talkback_readout_unread"),
    ),
)

private object LoadingListFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("mailbox_skeleton_shimmer")),
)

internal object LoadingRowFingerprint : Fingerprint(
    classFingerprint = LoadingListFingerprint,
    returnType = "V",
    filters = listOf(
        fieldAccess(type = "F", opcode = Opcode.SGET),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            parameters = listOf("L", "F"),
            returnType = "L",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
        methodCall(parameters = listOf("L", "L", "L", "I"), returnType = "V", opcode = Opcode.INVOKE_STATIC),
        methodCall(parameters = listOf("L", "L"), returnType = "V", opcode = Opcode.INVOKE_STATIC),
        string("invalid weight; must be greater than zero"),
    ),
)

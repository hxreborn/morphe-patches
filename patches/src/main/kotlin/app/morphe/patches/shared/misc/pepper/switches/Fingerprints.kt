/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.switches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val VIEW_GROUP = "Landroid/view/ViewGroup;"
private const val WIDGET_FRAME_ID = 0x01020018L
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private val PUBLIC_STATIC_FINAL = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)

private const val M2_THUMB_TRAVEL_DP = 14f
private const val M2_TRACK_WIDTH_DP = 34f
private const val M2_TRACK_HEIGHT_DP = 20f
private const val M2_TRACK_STROKE_DP = 14f
private const val M2_THUMB_DIAMETER_DP = 20f

internal object PreferenceWidgetInflateFingerprint : Fingerprint(
    name = "onCreateViewHolder",
    returnType = "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;",
    parameters = listOf(VIEW_GROUP, "I"),
    filters = listOf(
        literal(WIDGET_FRAME_ID),
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "inflate",
            parameters = listOf("I", VIEW_GROUP),
        ),
    ),
)

internal object ComposeSwitchFingerprint : Fingerprint(
    accessFlags = PUBLIC_STATIC_FINAL,
    returnType = "V",
    parameters = listOf("Z", FUNCTION1, "L", "Z", "L", "L", "L", "I"),
    filters = listOf(
        literal(M2_THUMB_TRAVEL_DP),
        methodCall(definingClass = "Ljava/util/LinkedHashMap;", name = "<init>"),
        methodCall(parameters = listOf("L", "F"), returnType = "L", opcode = Opcode.INVOKE_STATIC),
        literal(M2_TRACK_WIDTH_DP, location = MatchAfterWithin(2)),
        literal(M2_TRACK_HEIGHT_DP, location = MatchAfterWithin(2)),
        methodCall(
            parameters = listOf("L", "F", "F"),
            returnType = "L",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(2),
        ),
    ),
)

internal const val SWITCH_STATE_COLORS = 4

internal fun composeSwitchThumbFingerprint(switchClass: String, colors: String): Fingerprint {
    fun stateColors() = List(SWITCH_STATE_COLORS) {
        fieldAccess(definingClass = colors, type = "J", opcode = Opcode.IGET_WIDE)
    }
    return Fingerprint(
        definingClass = switchClass,
        accessFlags = PUBLIC_STATIC_FINAL,
        returnType = "V",
        parameters = listOf("Z", "Z", colors, FUNCTION0, "L", "L", "I"),
        filters = stateColors() + listOf(
            methodCall(name = "<init>", parameters = listOf("J"), returnType = "V"),
            methodCall(parameters = listOf("I", "L", "L", FUNCTION1), returnType = "V", opcode = Opcode.INVOKE_STATIC),
        ) + stateColors() + listOf(
            methodCall(name = "<init>", parameters = listOf("J"), returnType = "V"),
            literal(M2_THUMB_DIAMETER_DP),
            methodCall(
                parameters = listOf("L", "F"),
                returnType = "L",
                opcode = Opcode.INVOKE_STATIC,
                location = MatchAfterImmediately(),
            ),
            fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(1)),
            methodCall(
                parameters = listOf("L", "F", "L", "I"),
                returnType = "L",
                opcode = Opcode.INVOKE_STATIC,
                location = MatchAfterWithin(1),
            ),
        ),
    )
}

internal object ComposeSwitchTrackFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        literal(M2_TRACK_WIDTH_DP),
        literal(M2_TRACK_STROKE_DP, location = MatchAfterWithin(3)),
        methodCall(
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC_RANGE,
        ),
    ),
)

internal fun borderFingerprint(modifier: String, shape: String) = Fingerprint(
    accessFlags = PUBLIC_STATIC_FINAL,
    returnType = modifier,
    parameters = listOf(modifier, "F", "J", shape),
)

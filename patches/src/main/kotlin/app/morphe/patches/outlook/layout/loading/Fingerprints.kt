/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.loading

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method

private const val OBJECT = "Ljava/lang/Object;"
private const val PROGRESS_INDICATOR_DEFAULTS = "Lcom/microsoft/office/outlook/uicomposekit/ui/ProgressIndicatorDefaults;"
private const val SEMANTICS_RESULT_WINDOW = 1
private val COMPOSABLE_FUNCTION = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL)

internal object OutlookSpinnerFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/uicomposekit/ui/ProgressIndicatorKt;",
    accessFlags = COMPOSABLE_FUNCTION,
    returnType = "V",
    parameters = listOf("L", "J", "F", "F", "L", "I", "I"),
    filters = listOf(
        fieldAccess(definingClass = PROGRESS_INDICATOR_DEFAULTS, opcode = Opcode.SGET_OBJECT),
        methodCall(
            definingClass = PROGRESS_INDICATOR_DEFAULTS,
            parameters = emptyList(),
            returnType = "F",
            opcode = Opcode.INVOKE_VIRTUAL,
            location = MatchAfterImmediately(),
        ),
    ),
)

private fun materialSpinnerFingerprint(parameters: List<String>) = Fingerprint(
    accessFlags = COMPOSABLE_FUNCTION,
    returnType = "V",
    parameters = parameters,
    filters = listOf(
        methodCall(parameters = listOf("L"), returnType = "L"),
        fieldAccess(type = "F", opcode = Opcode.SGET, location = MatchAfterWithin(SEMANTICS_RESULT_WINDOW)),
        methodCall(
            parameters = listOf("L", "F"),
            returnType = "L",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
    ),
)

internal val Material2SpinnerFingerprint = materialSpinnerFingerprint(listOf("L", "J", "F", "J", "I", "L", "I", "I"))

internal val Material3SpinnerFingerprint = materialSpinnerFingerprint(listOf("L", "J", "F", "J", "I", "F", "L", "I", "I"))

internal fun androidViewFingerprint(modifier: String, composer: String) = Fingerprint(
    accessFlags = COMPOSABLE_FUNCTION,
    returnType = "V",
    parameters = listOf("L", modifier, "L", composer, "I", "I"),
    custom = { method, _ -> method.parameterTypes[0] == method.parameterTypes[2] },
    filters = listOf(
        methodCall(parameters = listOf("L", modifier, "L", "L", "L", composer, "I", "I"), returnType = "V"),
    ),
)

internal fun pullRefreshContentFingerprint(refreshingSpinner: Method) = Fingerprint(
    name = "invoke",
    returnType = OBJECT,
    parameters = listOf(OBJECT, OBJECT, OBJECT),
    filters = listOf(
        methodCall(refreshingSpinner),
        methodCall(
            parameters = listOf("L", "J", "L", "L", "I"),
            returnType = "V",
            opcode = Opcode.INVOKE_STATIC_RANGE,
        ),
    ),
)

internal fun pullProgressFingerprint(pullState: String) = Fingerprint(
    filters = listOf(
        methodCall(definingClass = pullState, parameters = emptyList(), returnType = "F", opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        methodCall(
            definingClass = pullState,
            parameters = emptyList(),
            returnType = "F",
            opcode = Opcode.INVOKE_VIRTUAL,
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.DIV_FLOAT_2ADDR, MatchAfterImmediately()),
    ),
)

internal fun pullRefreshIndicatorSizeFingerprint(indicatorClass: String, pullState: String) = Fingerprint(
    definingClass = indicatorClass,
    parameters = listOf("Z", pullState, "L", "J", "J", "Z", "L", "I"),
    returnType = "V",
    filters = listOf(
        fieldAccess(type = "F", opcode = Opcode.SGET),
        methodCall(
            parameters = listOf("L", "F"),
            returnType = "L",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
    ),
)

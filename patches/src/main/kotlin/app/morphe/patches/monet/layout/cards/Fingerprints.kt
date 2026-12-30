/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.monet.layout.cards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MINIMUM_CARDS = 4
internal const val NATIVE_MAXIMUM_CARDS = 20

private val COERCE_IN_PARAMETERS = listOf("I", "I", "I")

internal object CardLimitClampFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "I",
    parameters = listOf("I"),
    filters = listOf(
        literal(MINIMUM_CARDS),
        literal(NATIVE_MAXIMUM_CARDS),
        methodCall(returnType = "I", parameters = COERCE_IN_PARAMETERS),
    ),
)

internal object NumberPickerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I", "I", "I", "Z", "L", "L", "L", "L", "I"),
    filters = listOf(
        methodCall(returnType = "I", parameters = COERCE_IN_PARAMETERS),
    ),
)

internal object CardLimitChoicesFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        literal(NATIVE_MAXIMUM_CARDS),
        literal(MINIMUM_CARDS, location = MatchAfterImmediately()),
        methodCall(name = "<init>", parameters = listOf("I", "I", "I"), location = MatchAfterWithin(1)),
        methodCall(
            returnType = "Ljava/util/List;",
            parameters = listOf("Ljava/lang/Iterable;"),
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun cardPickerCallerFingerprint(picker: MethodReference) = Fingerprint(
    filters = listOf(
        literal(MINIMUM_CARDS),
        literal(NATIVE_MAXIMUM_CARDS),
        methodCall(reference = picker),
    ),
)

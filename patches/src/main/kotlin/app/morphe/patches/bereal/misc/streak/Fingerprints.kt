/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.streak

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object ComebackRecoveryToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Comeback(offer="),
)

internal fun comebackRecoveryCreationFingerprint(comebackType: String, none: FieldReference) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(reference = none, opcode = Opcode.SGET_OBJECT),
        newInstance(comebackType),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            definingClass = comebackType,
            name = "<init>",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object StreakSaveOfferEligibleToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Eligible(currentStreak="),
)

internal fun eligibilityCheckFingerprint(eligibleType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(newInstance(eligibleType)),
)

internal fun notEligibleSingletonFingerprint(eligibleInterfaces: List<String>) = Fingerprint(
    name = "<clinit>",
    interfaces = eligibleInterfaces,
    filters = listOf(fieldAccess(definingClass = "this", opcode = Opcode.SPUT_OBJECT)),
)

internal fun notEligibleReadFingerprint(notEligible: FieldReference) = Fingerprint(
    filters = listOf(fieldAccess(reference = notEligible, opcode = Opcode.SGET_OBJECT)),
)

internal object ComebackHomeBannerToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("ComebackHomeBannerUiModel(offerId="),
)

internal object SerializedComebackOfferToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("ComebackOfferDataModel(offerId="),
)

internal object StoredComebackOfferToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("StoredComebackOffer(offerId="),
)

internal fun storedComebackOfferConversionFingerprint(serializedType: String, storedType: String) = Fingerprint(
    isStatic = true,
    returnType = storedType,
    parameters = listOf(serializedType),
)

internal fun storedComebackOfferFlowFingerprint(conversion: MethodReference) = Fingerprint(
    name = "emit",
    filters = listOf(
        methodCall(reference = conversion),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal fun storedComebackOfferReadFingerprint(conversion: MethodReference) = Fingerprint(
    filters = listOf(
        methodCall(reference = conversion),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_OBJECT, location = MatchAfterImmediately()),
    ),
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audiomack.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PREMIUM_STATE_PUBLISH_WINDOW = 8
private const val LYRICS_CONFIGURATION_CONSTRUCTOR_WINDOW = 3
private const val LYRICS_CONFIGURATION_READ_WINDOW = 2

internal object LyricsConfigurationFingerprint : Fingerprint(
    name = "<init>",
    filters = listOf(
        string("lyrics"),
        methodCall(
            name = "<init>",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            location = MatchAfterWithin(LYRICS_CONFIGURATION_CONSTRUCTOR_WINDOW),
        ),
        fieldAccess(opcode = Opcode.IPUT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal fun lyricsAvailabilityFingerprint(configurationField: FieldReference) = Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = configurationField.definingClass,
            name = configurationField.name,
            type = configurationField.type,
            opcode = Opcode.IGET_OBJECT,
        ),
        methodCall(
            parameters = listOf(configurationField.type),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(LYRICS_CONFIGURATION_READ_WINDOW),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)

internal object PremiumRepositoryFingerprint : Fingerprint(
    parameters = emptyList(),
    strings = listOf("in_app_purchase_mode"),
)

internal object PremiumStatusFingerprint : Fingerprint(
    classFingerprint = PremiumRepositoryFingerprint,
    parameters = listOf("Z", "Ljava/lang/Long;"),
    returnType = "Z",
)

internal object PremiumStateFingerprint : Fingerprint(
    classFingerprint = PremiumRepositoryFingerprint,
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
    ),
)

internal object PremiumInitialStateFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    strings = listOf("revenuecat_expiry"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "valueOf", parameters = listOf("Z")),
    ),
)

internal fun premiumStatePublisherFingerprint(stateField: FieldReference) = Fingerprint(
    filters = listOf(
        fieldAccess(definingClass = stateField.definingClass, name = stateField.name, type = stateField.type),
        methodCall(
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "Z",
            location = MatchAfterWithin(PREMIUM_STATE_PUBLISH_WINDOW),
        ),
    ),
)

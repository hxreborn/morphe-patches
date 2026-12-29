/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.composer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ModelSelectorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/Object;", "L", "L", "L", "L", "I"),
    strings = listOf("ModelEffortSelector"),
)

internal object ComposerBarFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("search-model-selector-button"),
)

internal object ModeToggleFingerprint : Fingerprint(
    classFingerprint = ComposerBarFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "Z", "Z", "Z", "L", "L", "L", "I"),
)

internal object HeaderVoiceModeButtonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "L", "L", "L", "Z"),
    strings = listOf("voiceBars", "voiceBarsPhase"),
)

internal object SubmitButtonStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("SubmitButtonState(variant=", ", canAsk="),
)

internal object SubmitButtonStateConstructorFingerprint : Fingerprint(
    classFingerprint = SubmitButtonStateToStringFingerprint,
    name = "<init>",
    parameters = listOf("L", "Z"),
)

private val hiddenVariantName = string("Hidden")

internal val hiddenVariantField = fieldAccess(opcode = Opcode.SPUT_OBJECT)

private val voiceToVoiceVariantName = string("VoiceToVoice")

internal val voiceToVoiceVariantField = fieldAccess(opcode = Opcode.SPUT_OBJECT)

internal object SubmitButtonVariantEnumFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(hiddenVariantName, hiddenVariantField, voiceToVoiceVariantName, voiceToVoiceVariantField),
)

internal object HomeMicrophoneButtonFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            definingClass = "Lai/perplexity/shared/designsystem/icons/outline/MicrophoneKt;",
            name = "getMicrophone",
        ),
        string("icon_end_1"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf("L", "L", "Z", "Ljava/lang/String;", "L", "L", "L", "I"),
        ),
    ),
)

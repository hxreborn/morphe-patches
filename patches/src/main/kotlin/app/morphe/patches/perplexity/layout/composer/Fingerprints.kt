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

internal const val MICROPHONE_TAG = "search-view-microphone-button"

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

private val incognitoTag = string("incognito")

private fun animatedVisibilityCall() = methodCall(
    opcode = Opcode.INVOKE_STATIC_RANGE,
    returnType = "V",
    parameters = listOf("Z", "L", "L", "L", "Ljava/lang/String;", "L", "L", "I", "I"),
)

private val incognitoVisibilityCall = animatedVisibilityCall()

internal val microphoneVisibilityCall = animatedVisibilityCall()

internal object ComposerTrailingActionsFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(incognitoTag, incognitoVisibilityCall, microphoneVisibilityCall),
)

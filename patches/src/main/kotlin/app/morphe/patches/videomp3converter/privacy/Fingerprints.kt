/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.videomp3converter.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val ANSWER_PREFERENCE = "l_csnt_state"

private const val UMLAUT_SDK = "Lcom/umlaut/crowd/InsightCore;"
private const val CELLREBEL_SDK = "Lcom/cellrebel/sdk/CRMeasurementSDK;"

internal object AppCreateFingerprint : Fingerprint(
    definingClass = "Lcom/fundevs/app/mediaconverter/App;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

internal object AskDataSharingFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "L", "Z"),
    filters = listOf(
        string(ANSWER_PREFERENCE),
        string("wait_timeout"),
        string("l_csnt_juris"),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf("Z"), returnType = "V"),
    ),
)

internal object ClearAnswerOnUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/fundevs/app/mediaconverter/AppUpgradedReceiver;",
    name = "onReceive",
    filters = listOf(
        string("consent reset"),
        methodCall(definingClass = "Landroid/content/SharedPreferences\$Editor;", name = "remove"),
    ),
)

internal object ChangeDataSharingFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("consent_change", "stop cellrebel "),
)

internal object DataPartnersInstanceFingerprint : Fingerprint(
    classFingerprint = ChangeDataSharingFingerprint,
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    custom = { method, classDef -> method.returnType == classDef.type },
)

internal object UmlautInitFingerprint : Fingerprint(
    definingClass = UMLAUT_SDK,
    name = "init",
    parameters = listOf("Landroid/content/Context;", "[B"),
)

internal object UmlautInitAsyncFingerprint : Fingerprint(
    definingClass = UMLAUT_SDK,
    name = "initAsync",
)

internal object CellRebelInitFingerprint : Fingerprint(
    definingClass = CELLREBEL_SDK,
    name = "init",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

internal object CellRebelStartFingerprint : Fingerprint(
    definingClass = CELLREBEL_SDK,
    name = "startMeasuring",
    parameters = listOf("Landroid/content/Context;"),
)

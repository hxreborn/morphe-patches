/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.quality

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val LIST = "Ljava/util/List;"
internal const val STRING = "Ljava/lang/String;"
private const val SETTINGS_PANEL = "Lcom/transsion/tvplayer/TvPlayerSettingsPanel;"
private const val FOCUS_LEVEL = "Lcom/transsion/tvplayer/TvPlayerSettingsPanel\$FocusLevel;"
internal const val KEY_EVENT = "Landroid/view/KeyEvent;"

internal object CountryHeaderFingerprint : Fingerprint(
    strings = listOf("CountryIsoCodeHeader"),
)

internal object BuildTagFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf(),
    strings = listOf("getBuildTag fail e:"),
)

internal object SavedBuildTagFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("build_tag"),
        methodCall(name = "getString", returnType = STRING),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        string("X-Client-Build"),
    ),
)

internal object ResponseToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Response{protocol="),
)

internal object RequestToStringFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("Request{method="),
)

internal object DefaultStreamFingerprint : Fingerprint(
    isStatic = false,
    parameters = listOf(LIST),
    filters = listOf(
        methodCall(definingClass = "this", parameters = listOf(LIST), returnType = LIST),
        methodCall(definingClass = "this", parameters = listOf(), returnType = STRING),
        methodCall(parameters = listOf(), returnType = STRING),
        string("使用默认分辨率: 480P"),
    ),
)

internal object OptionRowFingerprint : Fingerprint(
    definingClass = SETTINGS_PANEL,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "setGravity"),
        methodCall(name = "inflate"),
        methodCall(name = "addView"),
    ),
)

internal object ConfirmOptionFingerprint : Fingerprint(
    definingClass = SETTINGS_PANEL,
    parameters = listOf(),
    filters = listOf(string("清晰度确认点击: option=")),
)

internal object SwitchSettingTypeFingerprint : Fingerprint(
    definingClass = SETTINGS_PANEL,
    isStatic = false,
    returnType = "V",
    filters = listOf(string("切换设置类型到 ")),
)

internal object HandlePanelKeyFingerprint : Fingerprint(
    definingClass = SETTINGS_PANEL,
    isStatic = false,
    returnType = "Z",
    parameters = listOf("I", KEY_EVENT),
    filters = listOf(fieldAccess(definingClass = SETTINGS_PANEL, type = FOCUS_LEVEL)),
)

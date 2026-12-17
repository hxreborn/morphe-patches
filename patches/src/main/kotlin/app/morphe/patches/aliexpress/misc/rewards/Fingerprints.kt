/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.rewards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val NET_SCENE_CLASS = "Lcom/alibaba/aliexpress/gundam/ocean/netscene/GdmOceanNetScene;"

internal object BaseActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/aliexpress/framework/base/AEBasicActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MtopBridgeRequestFingerprint : Fingerprint(
    strings = listOf("buildRequest", "parseParams error, param="),
)

internal object CommonRequestParametersFingerprint : Fingerprint(
    definingClass = NET_SCENE_CLASS,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("_lang"),
        methodCall(parameters = emptyList(), returnType = "Ljava/lang/String;", location = MatchAfterImmediately()),
        string("_currency"),
        methodCall(parameters = emptyList(), returnType = "Ljava/lang/String;", location = MatchAfterImmediately()),
    ),
)

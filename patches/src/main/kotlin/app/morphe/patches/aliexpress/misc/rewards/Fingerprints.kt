/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.aliexpress.misc.rewards

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val NET_SCENE_CLASS = "Lcom/alibaba/aliexpress/gundam/ocean/netscene/GdmOceanNetScene;"

internal object HomeActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/alibaba/aliexpresshd/home/ui/MainActivity;",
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

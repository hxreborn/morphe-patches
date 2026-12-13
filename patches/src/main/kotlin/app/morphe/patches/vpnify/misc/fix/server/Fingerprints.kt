/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.vpnify.misc.fix.server

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val JSON_OBJECT = "Lorg/json/JSONObject;"

internal object ServerDomainFingerprint : Fingerprint(
    strings = listOf("tlsauth", "expectcn"),
    filters = listOf(
        string("domain"),
        methodCall(definingClass = JSON_OBJECT, name = "getString", location = MatchAfterImmediately()),
    ),
)

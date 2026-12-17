/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.settings

import app.morphe.patcher.Fingerprint

internal object LoganBindingFingerprint : Fingerprint(strings = listOf("flutter_logan"))

internal object LoganMethodCallFingerprint : Fingerprint(
    classFingerprint = LoganBindingFingerprint,
    name = "onMethodCall",
    returnType = "V",
)

internal object FlutterInitFingerprint : Fingerprint(
    definingClass = "Lio/flutter/embedding/engine/FlutterJNI;",
    name = "init",
    parameters = listOf("Landroid/content/Context;", "[Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "I"),
    returnType = "V",
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.internetspeedmeter.misc.counters

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object InterfaceCountersInitializerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("traffic_interface1"),
        methodCall(definingClass = "Ljava/lang/System;", name = "loadLibrary"),
    ),
)

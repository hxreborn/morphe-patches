/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.pcapdroid.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object BillingClassFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("pcapdroid_supporter"),
)

internal object HasValidLicenseFingerprint : Fingerprint(
    classFingerprint = BillingClassFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/String;", name = "isEmpty"),
    ),
)

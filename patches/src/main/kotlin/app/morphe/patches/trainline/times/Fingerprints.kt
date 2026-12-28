/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.trainline.times

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object FormatPatternFingerprint : Fingerprint(
    definingClass = "Lcom/thetrainline/mvp/formatters/DateFormatSystemDefaultsWrapper;",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lcom/thetrainline/mvp/formatters/DateFormatSystemDefaultsWrapper\$Format;"),
    filters = listOf(
        methodCall(definingClass = "Ljava/text/DateFormat;", name = "getTimeInstance"),
    ),
)

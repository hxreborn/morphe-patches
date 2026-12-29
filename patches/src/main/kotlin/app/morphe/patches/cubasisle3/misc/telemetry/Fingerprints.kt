/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.cubasisle3.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object BugsnagManifestSettingsFingerprint : Fingerprint(
    filters = listOf(
        string("com.bugsnag.android.API_KEY"),
        methodCall(
            name = "getString",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "Ljava/lang/String;",
            location = MatchAfterImmediately(),
        ),
    ),
)

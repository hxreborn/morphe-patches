/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bettersleep.misc.fix.iterable

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object ExecuteIterableRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L",
    parameters = listOf("L"),
    strings = listOf("SDK-Request-Processor", "IterableRequest"),
)

internal object IterableTrampolineResumeFingerprint : Fingerprint(
    definingClass = "Lcom/iterable/iterableapi/IterableTrampolineActivity;",
    name = "onResume",
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.mymoveset.misc.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

private object TransportSchedulerConstructorFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf("Ljava/util/concurrent/Executor;", "L", "L", "L", "L"),
    custom = { _, classDef -> classDef.fields.any { it.type == "Ljava/util/logging/Logger;" } },
)

internal object ScheduleTransportEventFingerprint : Fingerprint(
    classFingerprint = TransportSchedulerConstructorFingerprint,
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    filters = listOf(methodCall(definingClass = "Ljava/util/concurrent/Executor;", name = "execute")),
)

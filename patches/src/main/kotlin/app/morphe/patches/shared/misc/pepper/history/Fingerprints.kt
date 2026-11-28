/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.history

import app.morphe.patcher.Fingerprint
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal const val MARK_AS_SEEN_PARAMETER = "mark_as_seen"
private val seenTrackedPathPrefixes = listOf("thread", "comment")

internal object SeenTrackedRequestFingerprint : Fingerprint(
    custom = { method, _ ->
        method.parameterIndexAnnotatedWith(MARK_AS_SEEN_PARAMETER) >= 0 && method.annotations.any { annotation ->
            annotation.elements.any { element ->
                val path = (element.value as? StringEncodedValue)?.value
                path != null && seenTrackedPathPrefixes.any { path.startsWith(it) }
            }
        }
    },
)

internal fun historyWorkerFingerprint(workerType: String) = Fingerprint(
    definingClass = workerType,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
)

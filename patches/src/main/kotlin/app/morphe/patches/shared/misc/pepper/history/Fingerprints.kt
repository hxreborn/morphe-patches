/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal const val MARK_AS_SEEN_PARAMETER = "mark_as_seen"
private val seenTrackedPathPrefixes = listOf("thread", "comment")

internal fun Method.markAsSeenParameterIndex() = parameters.indexOfFirst { parameter ->
    parameter.annotations.any { annotation ->
        annotation.elements.any { (it.value as? StringEncodedValue)?.value == MARK_AS_SEEN_PARAMETER }
    }
}

internal object SeenTrackedRequestFingerprint : Fingerprint(
    custom = { method, _ ->
        method.markAsSeenParameterIndex() >= 0 && method.annotations.any { annotation ->
            annotation.elements.any { element ->
                val path = (element.value as? StringEncodedValue)?.value
                path != null && seenTrackedPathPrefixes.any { path.startsWith(it) }
            }
        }
    },
)

internal fun requestCallFingerprint(request: Method) = Fingerprint(
    filters = listOf(methodCall(smali = descriptor(request))),
)

internal fun historyWorkerFingerprint(workerType: String) = Fingerprint(
    definingClass = workerType,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
)

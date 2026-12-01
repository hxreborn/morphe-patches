/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.history

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.analytics.WorkSuccessFingerprint
import app.morphe.patches.shared.misc.pepper.analytics.returnWorkSuccess
import app.morphe.patches.shared.misc.pepper.blankRequestArgument
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

private const val MINIMUM_SEEN_TRACKED_REQUEST_COUNT = 5

private val historyWorkerTypes = listOf(
    "Lcom/pepper/backroundjobs/worker/PostVisitThreadWorker;",
    "Lcom/pepper/backroundjobs/worker/PostShareThreadWorker;",
    "Lcom/pepper/backroundjobs/worker/SendPressedNotificationOcularEventWorker;",
)

@Suppress("unused")
val disableBrowsingHistoryPatch: Patch = patch(
    name = "Disable browsing history",
    description = "Stops visited, shared and seen deals from being recorded on your account.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        val successType = WorkSuccessFingerprint.match().classDef.type
        historyWorkerTypes.forEach { workerType ->
            historyWorkerFingerprint(workerType).match().method.returnWorkSuccess(successType)
        }

        val requests = SeenTrackedRequestFingerprint.matchAll().map { it.method }
        check(requests.size >= MINIMUM_SEEN_TRACKED_REQUEST_COUNT) {
            "Expected at least $MINIMUM_SEEN_TRACKED_REQUEST_COUNT seen-tracked requests, got ${requests.size}"
        }
        requests.forEach { request ->
            blankRequestArgument(request, request.parameterIndexAnnotatedWith(MARK_AS_SEEN_PARAMETER))
        }
        markPatchApplied("disableBrowsingHistory", disableBrowsingHistoryPatch)
    }
}

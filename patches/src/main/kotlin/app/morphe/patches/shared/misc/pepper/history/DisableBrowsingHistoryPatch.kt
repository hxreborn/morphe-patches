/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.history

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pepper.blankRequestArgument
import app.morphe.patches.shared.misc.pepper.parameterIndexAnnotatedWith
import app.morphe.patches.shared.misc.pepper.returnSuccessFromWorkers
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

private const val MINIMUM_SEEN_TRACKED_REQUEST_COUNT = 5

private val historyWorkerTypeSuffixes = listOf(
    "/PostVisitThreadWorker;",
    "/PostShareThreadWorker;",
    "/SendPressedNotificationOcularEventWorker;",
)

@Suppress("unused")
val disableBrowsingHistoryPatch: Patch = patch(
    name = "Disable browsing history",
    description = "Stops visited, shared and seen deals from being recorded on your account.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)

    execute {
        returnSuccessFromWorkers(historyWorkerTypeSuffixes) { historyWorkerFingerprint() }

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

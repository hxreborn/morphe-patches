/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipboard.layout.feed

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hidePaywalledStoriesPatch = patch(
    name = "Hide paywalled stories",
    description = "Hides stories labeled Subscription may be required in For You, topics and related stories. " +
        "Some paywalled stories have no label and still show. " +
        "If every newly loaded story would be hidden, Flipboard shows them.",
    default = false,
) {
    compatibleWith(AppCompatibilities.FLIPBOARD)

    dependsOn(filterFeedStoriesPatch)

    execute {
        hideStories("hidesPaywalledStories")
    }
}

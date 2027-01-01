/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.search

import app.morphe.patcher.patch.patch
import app.morphe.patches.movieboxtv.misc.response.movieBoxExtensionPatch
import app.morphe.patches.movieboxtv.misc.response.rewriteResponses
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val fixEmptySearchResultsPatch = patch(
    name = "Fix empty search results",
    description = "Finds movies and series that the search leaves out, such as titles with the word \"classroom\".",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX_TV)
    dependsOn(movieBoxExtensionPatch)

    execute {
        rewriteResponses("Lhx/search/TvSearchResults;")
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.redreader.misc.login

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.redreader.layout.filter.SETTINGS_ACTIVITY_TYPE
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.redreaderSettingsExtensionPatch
import app.morphe.patches.shared.misc.fillPatchNameIfPresent

private const val REDDIT_CLIENT_ID = "yH0aTnJEt6qUgGn835B4vg"

@Suppress("unused")
val fixLoginPatch: Patch = patch(
    name = "Fix login",
    description = "Enables Reddit login without entering a client ID.",
) {
    dependsOn(redreaderSettingsExtensionPatch)
    compatibleWith(AppCompatibilities.REDREADER, AppCompatibilities.REDREADER_ALPHA)

    execute {
        val authenticationFile = resourceFile("assets/reddit_auth.txt")
        if (!authenticationFile.exists()) {
            authenticationFile.parentFile.mkdirs()
            authenticationFile.writeText("\"$REDDIT_CLIENT_ID\"\n")
        }
    }

    finalize {
        fillPatchNameIfPresent(SETTINGS_ACTIVITY_TYPE, "fixLoginName", fixLoginPatch)
    }
}

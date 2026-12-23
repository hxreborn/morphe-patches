/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.buzzbox

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.ijiami.editIjiamiPayload
import app.morphe.patches.shared.misc.requireArm64StandardInstall

private const val BOTTOM_TAB_TYPE = "Lcom/transsion/home/enum/BottomTabType;"
private const val COMMUNITY_BOTTOM_TAB_VALUE = "BT_COMMUNITY"
private const val COMMUNITY_BOTTOM_TAB_ENUM_NAME = "ROOM"

private const val HOME_TAB_TYPE = "Lcom/transsion/home/enum/HomeTabType;"
private const val COMMUNITY_HOME_TAB_VALUE = "CommunityTab"
private const val COMMUNITY_HOME_TAB_ENUM_NAME = "SUB_ROOM"

@Suppress("unused")
val hideBuzzBoxPatch: Patch = patch(
    name = "Hide BuzzBox",
    description = "Removes the BuzzBox tabs from the bottom navigation bar and the home screen.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(hideBuzzBoxPatch)

        editIjiamiPayload {
            methodWithString(BOTTOM_TAB_TYPE, COMMUNITY_BOTTOM_TAB_VALUE)
                .replaceString(COMMUNITY_BOTTOM_TAB_VALUE, COMMUNITY_BOTTOM_TAB_ENUM_NAME)
            methodWithString(HOME_TAB_TYPE, COMMUNITY_HOME_TAB_VALUE)
                .replaceString(COMMUNITY_HOME_TAB_VALUE, COMMUNITY_HOME_TAB_ENUM_NAME)
        }
    }
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.quips

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal const val AUTO_PLAYBACK_SETTING = "Lcom/patreon/android/data/model/AutoPlaybackInFeedsSetting;"

internal object AutoPlaybackSettingParserFingerprint : Fingerprint(
    returnType = AUTO_PLAYBACK_SETTING,
    filters = listOf(string("More than one value matching ")),
)

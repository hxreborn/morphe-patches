/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audible.playback

import app.morphe.patcher.Fingerprint

internal object MediaSessionPlayFingerprint : Fingerprint(
    definingClass = "Lcom/audible/application/mediabrowser/media/AudibleMediaSessionCallback;",
    returnType = "V",
    parameters = listOf(
        "Lcom/audible/application/mediacommon/common/MediaControllerInfo;",
        "Ljava/lang/Integer;",
    ),
)

internal object MainNavigationCreateFingerprint : Fingerprint(
    definingClass = "Lcom/audible/application/MainNavigationActivity;",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    custom = { method, _ -> method.name != "onSaveInstanceState" },
)

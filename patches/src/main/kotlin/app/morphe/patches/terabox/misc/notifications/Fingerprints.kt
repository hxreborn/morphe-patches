/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance

private const val TOOLBAR_SOURCE = "Keep_Active_Notification"

internal object ReminderMessageFingerprint : Fingerprint(
    name = "handleMessage",
    interfaces = listOf("Lcom/dubox/drive/base/utils/IEventHandler;"),
    returnType = "V",
    parameters = listOf("Landroid/os/Message;"),
    filters = listOf(newInstance("Lcom/dubox/drive/push/CleanStoragePushConfig;")),
)

internal object ToolbarSupportedFingerprint : Fingerprint(
    definingClass = "Lcom/dubox/drive/service/DuboxService;",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("LM-K200"),
)

internal object ToolbarNotificationFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Landroid/app/Notification;",
    parameters = listOf(
        "Landroid/content/Context;",
        "I",
        "Lcom/dubox/drive/util/OnNotificationRepostCallback;",
    ),
    filters = listOf(newInstance("Landroid/content/Intent;")),
    strings = listOf(TOOLBAR_SOURCE),
)

internal object ToolbarImagesLoadedFingerprint : Fingerprint(
    interfaces = listOf("Lcom/dubox/drive/util/OnRemoteImageLoadFinishCallback;"),
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(TOOLBAR_SOURCE),
)

internal object RefreshToolbarFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("new_logo_refresh_push"),
)

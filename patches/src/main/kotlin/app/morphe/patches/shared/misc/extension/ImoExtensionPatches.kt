/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val imoGmsCoreSupportExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/imo-gms-core-support.mpe")
}

internal val imoHideVoiceClubTabExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/imo-hide-voice-club-tab.mpe")
}

internal val imoSendLongMessagesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/imo-send-long-messages.mpe")
}

internal val imoKeepDeletedMessagesExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/imo-keep-deleted-messages.mpe")
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch


internal val viberSettingsExtensionPatch = patch {
    dependsOn(sharedPatchesMenuExtensionPatch, sharedHostedComponentsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-settings.mpe")
}

internal val viberDisableAiFeaturesExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-disable-ai-features.mpe")
}

internal val viberCompactChatGptRepliesExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-compact-chatgpt-replies.mpe")
}

internal val viberFilterBusinessChatsExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-filter-business-chats.mpe")
}

internal val viberMuteBusinessChatsExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-mute-business-chats.mpe")
}

internal val viberRemoveChatPaymentActionsExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-remove-chat-payment-actions.mpe")
}

internal val viberGmsCoreSupportExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/viber-gms-core-support.mpe")
}

internal val viberDisappearingMediaPrivacyExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-disappearing-media-privacy.mpe")
}

internal val viberKeepDeletedMessagesExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-keep-deleted-messages.mpe")
}

internal val viberFixDraftChatTimeExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/viber-fix-draft-chat-time.mpe")
}

internal val viberShowWhoCalledInGroupsExtensionPatch = patch {
    extendWithLicensed("extensions/hxreborn/viber-show-who-called-in-groups.mpe")
}

internal val viberKeepEditHistoryExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch, sharedDimensionsExtensionPatch, sharedPatchesSavedDataExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-keep-edit-history.mpe")
}

internal val viberRemoveListGapsExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-remove-list-gaps.mpe")
}

internal val viberUnfiledChatsExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-unfiled-chats.mpe")
}

internal val viberHideFolderedGroupsExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-hide-foldered-groups.mpe")
}

internal val viberIgnoreAccentsInContactSearchExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-ignore-accents-in-contact-search.mpe")
}

internal val viberFloatingNavigationBarExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch, sharedGlassNavigationExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-floating-navigation-bar.mpe")
}

internal val viberBackupFolderExtensionPatch = patch {
    dependsOn(viberSettingsExtensionPatch, sharedDocumentPickerExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-backup-folder.mpe")
}

internal val viberChatBackupToFileExtensionPatch = patch {
    dependsOn(viberBackupFolderExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-chat-backup-to-file.mpe")
}

internal val viberExportContactPhotosExtensionPatch = patch {
    dependsOn(viberBackupFolderExtensionPatch, sharedStreamsExtensionPatch)
    extendWithLicensed("extensions/hxreborn/viber-export-contact-photos.mpe")
}

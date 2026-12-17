/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.extension

import app.morphe.patcher.patch.patch

internal val deepseekSettingsExtensionPatch = patch {
    dependsOn(
        sharedPatchesMenuExtensionPatch,
        sharedHostedComponentsExtensionPatch,
        sharedNightModeExtensionPatch,
        sharedDimensionsExtensionPatch,
        sharedActivityCallbacksAdapterExtensionPatch,
    )
    extendWith("extensions/hxreborn/deepseek-settings.mpe")
}

internal val deepseekThemeExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-theme.mpe")
}

internal val deepseekShumeiExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-shumei.mpe")
}

internal val deepseekChatExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-chat.mpe")
}

internal val deepseekGreetingExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-greeting.mpe")
}

internal val deepseekCacheExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-cache.mpe")
}

internal val deepseekTrainingExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-training.mpe")
}
internal val deepseekVoiceExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-voice.mpe")
}
internal val deepseekPasteExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-paste.mpe")
}
internal val deepseekMessageMenuExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch, sharedDocumentPickerExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-message-menu.mpe")
}
internal val deepseekStatisticsExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-statistics.mpe")
}
internal val deepseekBubbleExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-bubble.mpe")
}
internal val deepseekSafeModeExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-safemode.mpe")
}
internal val deepseekSwipeExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-swipe.mpe")
}
internal val deepseekLauncherIconExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-launchericon.mpe")
}
internal val deepseekWhaleExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-whale.mpe")
}
internal val deepseekBackupExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch, sharedDocumentPickerExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-backup.mpe")
}
internal val deepseekWallpaperExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch, sharedPatchesSavedDataExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-wallpaper.mpe")
}
internal val deepseekAvatarExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch, sharedPatchesSavedDataExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-avatar.mpe")
}

internal val deepseekBehaviorExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-behavior.mpe")
}
internal val deepseekTextWaveExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-textwave.mpe")
}
internal val deepseekKeywordRainExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-keywordrain.mpe")
}

internal val deepseekInstructionsExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-instructions.mpe")
}

internal val deepseekQuotaExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-quota.mpe")
}

internal val deepseekModelsExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-models.mpe")
}
internal val deepseekAttachmentsExtensionPatch = patch {
    dependsOn(deepseekSettingsExtensionPatch)
    extendWith("extensions/hxreborn/deepseek-attachments.mpe")
}

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.layout.home

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val ASSISTANT_BANNER_KEY = "assistant-banner"
internal const val SAMSUNG_ASSISTANT_CARD_KEY = "samsung-assistant-setup-card"

internal object HomeBannerCardFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf(ASSISTANT_BANNER_KEY, SAMSUNG_ASSISTANT_CARD_KEY),
)

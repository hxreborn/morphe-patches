/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

internal object ModelSwitchSuggestionTipFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;", "Z", "L", "L", "L", "I"),
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.input.model.ModelSwitchSuggestionTip (ModelSwitchSuggestionTip.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

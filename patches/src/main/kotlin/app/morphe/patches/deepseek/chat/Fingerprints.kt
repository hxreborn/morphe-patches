/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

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

internal object AssistantThinkingItemFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "I", "L", "L", "L", "L", "L", "L", "I"),
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.chat.session.components.message_items.assistant.fragment." +
                "AssistantThinkingItem (AssistantThinkingItem.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SETTINGS_PAGE_SINGLETONS =
    "com.deepseek.chat.ui.pages.settings.ComposableSingletons\$SettingsPageKt"

internal object ApplicationAttachFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/App;",
    name = "attachBaseContext",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    filters = listOf(methodCall(opcode = Opcode.INVOKE_SUPER, name = "attachBaseContext", location = MatchFirst())),
)

internal object SettingItemFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.settings.components.SettingItem (SettingItem.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object SettingsPageContentFingerprint : Fingerprint(
    filters = listOf(
        string(
            "com.deepseek.chat.ui.pages.settings.SettingsPageContent (SettingsPage.kt:",
            StringComparisonType.STARTS_WITH,
        ),
    ),
)

internal object FontSizeTitleFingerprint : Fingerprint(
    filters = listOf(
        string("$SETTINGS_PAGE_SINGLETONS.lambda\$", StringComparisonType.STARTS_WITH),
        resourceLiteral(ResourceType.STRING, "font_size"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf(
                "Ljava/lang/String;", "L", "J", "L", "J", "L", "J", "L", "J", "I", "Z", "I", "I", "L", "L", "L",
                "I", "I", "I",
            ),
        ),
    ),
)

internal object FontSizeIconFingerprint : Fingerprint(
    filters = listOf(
        string("$SETTINGS_PAGE_SINGLETONS.lambda\$", StringComparisonType.STARTS_WITH),
        resourceLiteral(ResourceType.DRAWABLE, "ic_size_regular"),
        methodCall(parameters = listOf("I", "I", "L"), returnType = "L"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            returnType = "V",
            parameters = listOf("L", "Ljava/lang/String;", "L", "J", "L", "I", "I"),
        ),
    ),
)

internal object MmkvDefaultFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/mmkv/MMKV;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    returnType = "Lcom/tencent/mmkv/MMKV;",
    strings = listOf("DefaultMMKV"),
)

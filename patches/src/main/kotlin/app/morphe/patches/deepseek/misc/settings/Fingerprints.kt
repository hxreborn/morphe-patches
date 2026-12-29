/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val TEXT_DEFAULTS_MASK = 0x3fffe

private const val TEXT_ARGUMENTS_WINDOW = 30

private const val SECTION_FLAG_WINDOW = 3

internal object ApplicationAttachFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/App;",
    name = "attachBaseContext",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    filters = listOf(methodCall(opcode = Opcode.INVOKE_SUPER, name = "attachBaseContext", location = MatchFirst())),
)

internal object MainActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

private val settingItemCall = methodCall(
    opcode = Opcode.INVOKE_VIRTUAL_RANGE,
    returnType = "V",
    parameters = listOf("L", "L", "Z", "Z", "Z", "J", "L", "L", "L", "F", "L", "L", "L", "L", "I", "I", "I"),
)

internal object AppSettingsSectionFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = "Ljava/lang/String;"),
        settingItemCall,
        settingItemCall,
        fieldAccess(
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            location = MatchAfterWithin(SECTION_FLAG_WINDOW),
        ),
    ),
)

internal object FontSizeTitleFingerprint : Fingerprint(
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "font_size"),
        literal(TEXT_DEFAULTS_MASK, location = MatchAfterWithin(TEXT_ARGUMENTS_WINDOW)),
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

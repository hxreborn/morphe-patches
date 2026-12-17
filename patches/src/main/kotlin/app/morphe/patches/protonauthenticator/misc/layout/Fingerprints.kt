/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.protonauthenticator.shared.resourceIdRead
import com.android.tools.smali.dexlib2.Opcode

private const val SECTION_CALL_DISTANCE = 3

internal object DiscoverModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("SettingsMasterDiscoverModel(uninstalledProtonApps="),
)

internal object DiscoverModelConstructorFingerprint : Fingerprint(
    classFingerprint = DiscoverModelToStringFingerprint,
    name = "<init>",
    custom = { method, _ -> method.parameterTypes.firstOrNull() == "Ljava/util/List;" },
)

internal object PassBannerFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(resourceIdRead(ResourceType.STRING, "settings_pass_banner_description")),
)

internal object SpreadTheWordRowsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceIdRead(ResourceType.STRING, "settings_spread_the_word_section"),
        methodCall(
            parameters = listOf("[Ljava/lang/Object;"),
            returnType = "Ljava/util/List;",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(30),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            parameters = listOf("Ljava/lang/String;", "Ljava/util/List;", "L", "I"),
            returnType = "V",
            location = MatchAfterWithin(SECTION_CALL_DISTANCE),
        ),
    ),
)

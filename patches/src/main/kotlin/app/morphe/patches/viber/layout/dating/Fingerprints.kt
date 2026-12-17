/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.dating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patches.viber.shared.preferenceFilters
import com.android.tools.smali.dexlib2.Opcode

private const val DATING_ROW_CREATION_WINDOW = 2
private const val DATING_ROW_TITLE_WINDOW = 1

internal object DatingSettingsRowFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        resourceLiteral(
            ResourceType.STRING,
            "pref_category_dating_key",
            location = MatchAfterWithin(DATING_ROW_CREATION_WINDOW),
        ),
        resourceLiteral(
            ResourceType.STRING,
            "more_dating",
            location = MatchAfterWithin(DATING_ROW_TITLE_WINDOW),
        ),
    ),
)

internal object DatingTopBarIconPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("dating_is_show_viber_dating_icon"),
)

internal object DatingChatsBannerOpenFingerprint : Fingerprint(
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/viber/voip/feature/dating/presentation/DatingLaunchOrigin\$DatingEss;",
            name = "INSTANCE",
        ),
    ),
)

internal object DatingChatsBannerVisibilityFingerprint : Fingerprint(
    classFingerprint = DatingChatsBannerOpenFingerprint,
    isStatic = false,
    parameters = listOf("Z"),
)

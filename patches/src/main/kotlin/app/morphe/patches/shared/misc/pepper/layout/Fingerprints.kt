/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

private const val SUGGESTIONS_HEADER_DISTANCE = 20
private const val ALERT_BANNER_TITLE_DISTANCE = 30

internal object DealSuggestionsSectionFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
        resourceLiteral(
            ResourceType.STRING,
            "header_suggestions",
            location = MatchAfterWithin(SUGGESTIONS_HEADER_DISTANCE),
        ),
    ),
)

internal object DealAlertSuggestionsSectionFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN),
        resourceLiteral(
            ResourceType.STRING,
            "thread_detail_suggested_keywords_banner_title",
            location = MatchAfterWithin(ALERT_BANNER_TITLE_DISTANCE),
        ),
    ),
)

internal object DealVotePromptFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    filters = listOf(resourceLiteral(ResourceType.STRING, "thread_secondary_vote_title")),
)

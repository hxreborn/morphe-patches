/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.nextdoor.misc.sharing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val NAME_COMPARISON_WINDOW = 6
private const val URI_BUILDER = "Landroid/net/Uri\$Builder;"

internal val utmCampaignName = string("utm_campaign")
internal val campaignNameComparison = methodCall(
    opcode = Opcode.INVOKE_STATIC,
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    returnType = "Z",
    location = MatchAfterWithin(NAME_COMPARISON_WINDOW),
)
internal val campaignAppend = methodCall(definingClass = URI_BUILDER, name = "appendQueryParameter")
internal val shareIdAppendResult = opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately())

internal object ShareLinkFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        utmCampaignName,
        campaignNameComparison,
        string("share_platform"),
        campaignAppend,
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        string("share_action_id", location = MatchAfterImmediately()),
        methodCall(
            definingClass = URI_BUILDER,
            name = "appendQueryParameter",
            location = MatchAfterImmediately(),
        ),
        shareIdAppendResult,
    ),
)

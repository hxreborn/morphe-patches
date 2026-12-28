/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.header

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

private const val HOME_ACTIVITY = "Lcom/viber/voip/HomeActivity;"
private const val SET_TITLE_WINDOW = 12

private val setToolbarTitle = methodCall(
    definingClass = "Landroidx/appcompat/widget/Toolbar;",
    name = "setTitle",
    parameters = listOf("Ljava/lang/CharSequence;"),
)

internal object SelectedTabTitleFingerprint : Fingerprint(
    definingClass = HOME_ACTIVITY,
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "search_call_header"),
        setToolbarTitle,
        setToolbarTitle,
    ),
)

internal object LoadedLogoTitleFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = HOME_ACTIVITY),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
        methodCall(name = "getSupportActionBar", location = MatchAfterImmediately()),
        methodCall(
            parameters = listOf("Ljava/lang/CharSequence;"),
            returnType = "V",
            location = MatchAfterWithin(SET_TITLE_WINDOW),
        ),
    ),
)

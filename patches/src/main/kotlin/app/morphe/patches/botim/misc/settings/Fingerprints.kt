/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val ABOUT_HANDLER = "supportAboutHandler"

internal object SettingsPageHandlersFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string(ABOUT_HANDLER),
        methodCall(
            parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
    definingClass = "Lim/thebot/main/main_page/profile/ProfileActivity;",
)

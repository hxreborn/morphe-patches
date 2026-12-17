/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val MAIN_ACTIVITY = "Lim/thebot/main/main_page/MainActivity;"

private const val ALL_TAB_TYPE_CHECK_WINDOW = 1

internal object TabFragmentFactoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroidx/fragment/app/Fragment;",
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        newInstance("Lim/thebot/main/main_page/home/HomeFragment;"),
        opcode(Opcode.INSTANCE_OF),
        newInstance("Lim/thebot/main/main_page/calls/CallsFragment;"),
    ),
    definingClass = MAIN_ACTIVITY,
)

internal object AllTabFragmentFactoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroidx/fragment/app/Fragment;",
    filters = listOf(
        opcode(Opcode.INSTANCE_OF),
        newInstance(
            "Lim/thebot/main/main_page/all/AllFragment;",
            MatchAfterWithin(ALL_TAB_TYPE_CHECK_WINDOW),
        ),
    ),
    definingClass = MAIN_ACTIVITY,
)

internal object TabMapFingerprint : Fingerprint(
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
    definingClass = MAIN_ACTIVITY,
)

internal object SelectedTabInitializerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("key_selected_tab"),
    definingClass = MAIN_ACTIVITY,
)

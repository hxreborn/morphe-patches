/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wattpad.layout.socialfeed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val UPDATES_ACTIVITY = "Lwp/wattpad/social/SocialHubActivity;"

private const val TAB_ADAPTER = "Lwp/wattpad/social/adapters/SocialHubTabFragmentAdapter;"
internal const val TAB_TYPE = "Lwp/wattpad/social/adapters/SocialHubTabFragmentAdapter\$SocialHubTabType;"
private const val SELECTED_TAB_POSITION = "currentSelectedTabPosition"

internal object UpdatesTabsFingerprint : Fingerprint(
    definingClass = TAB_ADAPTER,
    name = "<init>",
    filters = listOf(
        fieldAccess(definingClass = TAB_TYPE, name = "SOCIAL_FEED"),
        fieldAccess(definingClass = TAB_TYPE, name = "NOTIFICATIONS"),
        fieldAccess(definingClass = TAB_TYPE, name = "MESSAGES"),
        opcode(Opcode.FILLED_NEW_ARRAY, MatchAfterImmediately()),
    ),
)

internal object UpdatesOnCreateFingerprint : Fingerprint(
    definingClass = UPDATES_ACTIVITY,
    name = "onCreate",
    filters = listOf(
        string("initial_tab_position"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "getIntExtra"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(definingClass = UPDATES_ACTIVITY, name = "socialFeedTitle", opcode = Opcode.IPUT_OBJECT),
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "setVisibility",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(definingClass = UPDATES_ACTIVITY, name = SELECTED_TAB_POSITION, opcode = Opcode.IPUT),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(definingClass = "Lwp/wattpad/social/SocialHubTab;"),
    ),
)

internal object UpdateSelectedTabFingerprint : Fingerprint(
    definingClass = UPDATES_ACTIVITY,
    name = "updateSelectedTabUI",
    filters = listOf(
        fieldAccess(definingClass = TAB_TYPE, name = "NOTIFICATIONS"),
        opcode(Opcode.IF_NE, MatchAfterImmediately()),
    ),
)

internal object SelectedTabPositionFingerprint : Fingerprint(
    definingClass = UPDATES_ACTIVITY,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL, AccessFlags.SYNTHETIC),
    returnType = "I",
    parameters = listOf(UPDATES_ACTIVITY),
    filters = listOf(
        fieldAccess(definingClass = UPDATES_ACTIVITY, name = SELECTED_TAB_POSITION, opcode = Opcode.IGET),
    ),
)

internal object NotificationsLoadedFingerprint : Fingerprint(
    definingClass = "Lwp/wattpad/social/ui/NotificationCenterFragment\$refreshTopOfList\$1;",
    name = "onNotificationRetrievalSuccess",
    filters = listOf(
        methodCall(name = "getActivity"),
        methodCall(name = "updateEmptyState"),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately()),
    ),
)

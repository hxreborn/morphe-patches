/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.viber.calls;

import java.util.Set;

import android.view.View;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class GroupCallers {

    private static final Set<String> INCOMING_CALL_TYPES = Set.of("missed_call_group", "missed_call_group_video",
            "incoming_call_group", "incoming_call_group_video", "answ_another_dev_group",
            "answ_another_dev_group_video");

    private GroupCallers() {
    }

    static int callerFormat() {
        return 0;
    }

    public static void showCaller(TextView subtitle, String callType, boolean groupChat, String caller) {
        if (!groupChat || caller == null || caller.isEmpty() || callType == null
                || !INCOMING_CALL_TYPES.contains(callType)) {
            return;
        }
        subtitle.setText(subtitle.getResources().getString(callerFormat(), caller));
        subtitle.setVisibility(View.VISIBLE);
    }

}

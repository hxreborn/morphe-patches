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
package app.hxreborn.extension.viber.chats;

import java.util.LinkedHashMap;
import java.util.Map;

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class BusinessChatInfo {

    private static final long MUTED_FOREVER = -1;

    private BusinessChatInfo() {
    }

    /**
     * Viber hides the info page with the Mute chat switch while its experiment is off and reports no sections. Every
     * section is then turned on, which is the page Viber ships for that experiment.
     */
    public static Map<Object, Boolean> sections(Map<Object, Boolean> sections, Iterable<?> allSections) {
        return sections(sections, allSections, PatchSettings.muteBusinessChats());
    }

    static Map<Object, Boolean> sections(Map<Object, Boolean> sections, Iterable<?> allSections, boolean enabled) {
        if (!enabled || allSections == null) {
            return sections;
        }
        Map<Object, Boolean> shown = new LinkedHashMap<>();
        for (Object section : allSections) {
            shown.put(section, Boolean.TRUE);
        }
        return shown;
    }

    public static boolean showsAccountPage(boolean noSections, boolean systemAccount) {
        return showsAccountPage(noSections, systemAccount, PatchSettings.muteBusinessChats());
    }

    static boolean showsAccountPage(boolean noSections, boolean systemAccount, boolean enabled) {
        return noSections || (enabled && systemAccount);
    }

    public static boolean unmuteMissingFromServer(boolean muted, long muteEndTime) {
        return unmuteMissingFromServer(muted, muteEndTime, System.currentTimeMillis(),
                PatchSettings.muteBusinessChats());
    }

    static boolean unmuteMissingFromServer(boolean muted, long muteEndTime, long now, boolean enabled) {
        boolean muteStillRuns = muteEndTime == MUTED_FOREVER || muteEndTime > now;
        return muted && !(enabled && muteStillRuns);
    }
}

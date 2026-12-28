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
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;

import app.hxreborn.extension.deepseek.PatchSettings;

final class OwnedSessions {

    private static final String LINE_END = "\n";

    private static final char ACCOUNT_END = '/';

    private final SharedPreferences preferences;

    private final HiddenSessions hiddenSessions;

    private final Set<String> inUse = new HashSet<>();

    OwnedSessions(SharedPreferences preferences, HiddenSessions hiddenSessions) {
        this.preferences = preferences;
        this.hiddenSessions = hiddenSessions;
        for (String entry : entries()) {
            hiddenSessions.hide(sessionId(entry));
        }
    }

    synchronized boolean add(String accountId, String sessionId) {
        this.inUse.add(sessionId);
        this.hiddenSessions.hide(sessionId);
        List<String> entries = entries();
        entries.add(accountId + ACCOUNT_END + sessionId);
        return save(entries);
    }

    synchronized void release(String sessionId) {
        this.inUse.remove(sessionId);
    }

    synchronized boolean forget(String sessionId) {
        List<String> kept = new ArrayList<>();
        for (String entry : entries()) {
            if (!sessionId(entry).equals(sessionId)) {
                kept.add(entry);
            }
        }
        boolean saved = save(kept);
        this.hiddenSessions.showLater(sessionId);
        return saved;
    }

    synchronized boolean hasLeftovers() {
        for (String entry : entries()) {
            if (!this.inUse.contains(sessionId(entry))) {
                return true;
            }
        }
        return false;
    }

    synchronized List<String> leftoversOf(String accountId) {
        List<String> leftovers = new ArrayList<>();
        for (String entry : entries()) {
            String sessionId = sessionId(entry);
            if (entry.equals(accountId + ACCOUNT_END + sessionId) && !this.inUse.contains(sessionId)) {
                leftovers.add(sessionId);
            }
        }
        return leftovers;
    }

    private List<String> entries() {
        List<String> entries = new ArrayList<>();
        for (String entry : this.preferences.getString(PatchSettings.LOCAL_API_OWNED_SESSIONS, "").split(LINE_END)) {
            if (entry.indexOf(ACCOUNT_END) > 0) {
                entries.add(entry);
            }
        }
        return entries;
    }

    @SuppressLint("ApplySharedPref")
    private boolean save(List<String> entries) {
        StringBuilder text = new StringBuilder();
        for (String entry : entries) {
            text.append(entry).append(LINE_END);
        }
        return this.preferences.edit().putString(PatchSettings.LOCAL_API_OWNED_SESSIONS, text.toString()).commit();
    }

    private static String sessionId(String entry) {
        return entry.substring(entry.lastIndexOf(ACCOUNT_END) + 1);
    }

}

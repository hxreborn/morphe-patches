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
package app.hxreborn.extension.deepseek.localapi.settings;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.access.ApiKeySource;
import app.hxreborn.extension.deepseek.localapi.access.ApiKeys;

public final class LocalApiSettings implements ApiKeySource {

    public static final int DEFAULT_PORT = 8765;

    public boolean isSwitchedOn() {
        return PatchSettings.isEnabled(PatchSettings.LOCAL_API, false);
    }

    boolean saveSwitch(boolean on) {
        boolean saved = (!on || createKeyIfMissing()) && PatchSettings.setEnabled(PatchSettings.LOCAL_API, on);
        if (saved && on) {
            new SavedCaptchaHold().setPending(false);
        }
        return saved;
    }

    public int port() {
        return PatchSettings.integer(PatchSettings.LOCAL_API_PORT, DEFAULT_PORT);
    }

    boolean savePort(int port) {
        return PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, port);
    }

    @Override
    public String currentKey() {
        return PatchSettings.text(PatchSettings.LOCAL_API_KEY);
    }

    boolean createKeyIfMissing() {
        return !currentKey().isEmpty() || replaceKey();
    }

    boolean replaceKey() {
        return PatchSettings.setText(PatchSettings.LOCAL_API_KEY, ApiKeys.generate());
    }

}

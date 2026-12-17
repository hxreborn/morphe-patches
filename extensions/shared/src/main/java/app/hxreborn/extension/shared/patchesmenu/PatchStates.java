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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class PatchStates {

    private final Map<String, RestartSetting> switches = new HashMap<>();

    private final Map<String, Boolean> reported = new HashMap<>();

    public void trackSwitch(String patchName, RestartSetting setting) {
        if (patchName != null && setting != null) {
            this.switches.put(patchName, setting);
        }
    }

    public void report(String patchName, boolean active) {
        if (patchName != null) {
            this.reported.put(patchName, active);
        }
    }

    public Boolean state(String patchName) {
        RestartSetting setting = this.switches.get(patchName);
        Object value = (setting != null) ? setting.current() : null;
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return this.reported.get(patchName);
    }

    public Set<String> names() {
        Set<String> names = new LinkedHashSet<>(this.switches.keySet());
        names.addAll(this.reported.keySet());
        return names;
    }

    public void clear() {
        this.switches.clear();
        this.reported.clear();
    }

}

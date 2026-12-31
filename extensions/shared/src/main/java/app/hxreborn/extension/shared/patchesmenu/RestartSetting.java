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

import java.io.Serializable;
import java.util.Objects;

public final class RestartSetting {

    private final String key;

    private final RestartReminder reminder;

    private final RestartPolicy policy;

    private final Serializable original;

    private SettingValue value;

    private Serializable observed;

    RestartSetting(String key, RestartReminder reminder, RestartPolicy policy, Serializable original,
            SettingValue value) {
        this.key = key;
        this.reminder = reminder;
        this.policy = policy;
        this.original = original;
        this.value = value;
        this.observed = value.read();
    }

    public String key() {
        return this.key;
    }

    void observe(SettingValue value) {
        this.value = value;
        Serializable current = value.read();
        if (Objects.equals(this.original, current)) {
            this.observed = current;
        }
    }

    void synchronize() {
        this.observed = this.value.read();
    }

    public Serializable current() {
        return this.value.read();
    }

    boolean pending() {
        return this.policy.tracksChanges() && !Objects.equals(this.original, this.value.read());
    }

    public void changed() {
        Serializable current = this.value.read();
        if (Objects.equals(this.observed, current)) {
            return;
        }
        this.observed = current;
        if (this.policy.promptsOnChange() && !Objects.equals(this.original, current)) {
            this.reminder.changed();
        }
    }

}

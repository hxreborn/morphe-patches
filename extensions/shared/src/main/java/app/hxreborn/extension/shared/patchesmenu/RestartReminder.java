/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.shared.patchesmenu;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import android.os.Bundle;

public final class RestartReminder {

    private static final String SAVED_VALUES = "hx_patches_restart_values";

    private final RestartPresenter presenter;

    private final Runnable restart;

    private RunningValues runningValues = new RunningValues();

    private Map<String, Serializable> acknowledged = new HashMap<>();

    private final Map<String, Serializable> originals = new LinkedHashMap<>();

    private final Map<String, RestartSetting> settings = new LinkedHashMap<>();

    private RestartPrompt prompt;

    private boolean closing;

    private boolean restarting;

    public RestartReminder(RestartPresenter presenter, Runnable restart) {
        this.presenter = Objects.requireNonNull(presenter);
        this.restart = Objects.requireNonNull(restart);
    }

    void trackRunningValues(RunningValues runningValues) {
        this.runningValues = runningValues;
        this.acknowledged = runningValues.acknowledged();
    }

    public RestartSetting setting(String key, RestartPolicy policy, SettingValue value) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Restart setting key must not be empty");
        }
        Objects.requireNonNull(policy);
        Objects.requireNonNull(value);
        if (!policy.tracksChanges()) {
            return new RestartSetting(this, policy, value.read(), value);
        }
        RestartSetting existing = this.settings.get(key);
        if (existing != null) {
            existing.observe(value);
            return existing;
        }
        if (!this.originals.containsKey(key)) {
            this.originals.put(key, this.runningValues.running(key, value.read()));
        }
        RestartSetting setting = new RestartSetting(this, policy, this.originals.get(key), value);
        this.settings.put(key, setting);
        return setting;
    }

    public boolean requiresRestart() {
        for (RestartSetting setting : this.settings.values()) {
            if (setting.pending()) {
                return true;
            }
        }
        return false;
    }

    private boolean remindsOnLeave() {
        for (Map.Entry<String, RestartSetting> entry : this.settings.entrySet()) {
            RestartSetting setting = entry.getValue();
            if (setting.pending() && !(this.acknowledged.containsKey(entry.getKey())
                    && Objects.equals(this.acknowledged.get(entry.getKey()), setting.current()))) {
                return true;
            }
        }
        return false;
    }

    void acknowledge() {
        for (Map.Entry<String, RestartSetting> entry : this.settings.entrySet()) {
            if (entry.getValue().pending()) {
                this.runningValues.acknowledge(entry.getKey(), entry.getValue().current());
            }
        }
    }

    void changed() {
        requestRestart();
    }

    public void requestRestart() {
        for (RestartSetting setting : this.settings.values()) {
            setting.synchronize();
        }
        if (this.prompt == null) {
            show(null);
        }
    }

    public void leave(Runnable leave) {
        if (bypassLeave() || !remindsOnLeave()) {
            close(leave);
            return;
        }
        if (this.prompt != null) {
            this.prompt.leaveWith(leave);
            return;
        }
        show(leave);
    }

    private void show(Runnable leave) {
        this.prompt = new RestartPrompt(this, leave);
        this.presenter.show(this.prompt);
    }

    void dismissed(RestartPrompt prompt) {
        if (this.prompt == prompt) {
            this.prompt = null;
        }
    }

    public boolean bypassLeave() {
        return this.closing || this.restarting;
    }

    void close(Runnable leave) {
        boolean previous = this.closing;
        this.closing = true;
        try {
            leave.run();
        } finally {
            this.closing = previous;
        }
    }

    public void restart() {
        boolean previous = this.restarting;
        this.restarting = true;
        try {
            this.restart.run();
        } finally {
            this.restarting = previous;
        }
    }

    public void save(Bundle state) {
        state.putSerializable(SAVED_VALUES, new LinkedHashMap<>(this.originals));
    }

    @SuppressWarnings("deprecation")
    public void restore(Bundle state) {
        if (state == null) {
            return;
        }
        Serializable saved = state.getSerializable(SAVED_VALUES);
        if (!(saved instanceof Map<?, ?>)) {
            return;
        }
        for (Map.Entry<?, ?> entry : ((Map<?, ?>) saved).entrySet()) {
            if (entry.getKey() instanceof String
                    && (entry.getValue() == null || entry.getValue() instanceof Serializable)) {
                this.originals.put((String) entry.getKey(), (Serializable) entry.getValue());
            }
        }
    }

}

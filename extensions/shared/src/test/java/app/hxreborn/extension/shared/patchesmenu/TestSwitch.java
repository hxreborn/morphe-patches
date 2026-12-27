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

import android.content.Context;

final class TestSwitch implements PatchSwitch {

    private final String name;

    private final boolean applied;

    private boolean enabled;

    TestSwitch(String name, boolean applied) {
        this.name = name;
        this.applied = applied;
    }

    @Override
    public boolean isApplied() {
        return this.applied;
    }

    @Override
    public String patchName() {
        return this.name;
    }

    @Override
    public String description(Context context) {
        return this.name + " description";
    }

    @Override
    public String iconName() {
        return "test_icon";
    }

    @Override
    public String key() {
        return this.name;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return RestartPolicy.LIVE;
    }

    @Override
    public boolean isEnabled(Context context) {
        return this.enabled;
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        this.enabled = enabled;
        return true;
    }

}

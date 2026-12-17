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
package app.hxreborn.extension.shared.glass;

public enum LabelsMode {

    ALWAYS("always"), NONE("none");

    private final String key;

    LabelsMode(String key) {
        this.key = key;
    }

    public String key() {
        return this.key;
    }

    public static LabelsMode fromKey(String key) {
        for (LabelsMode mode : values()) {
            if (mode.key.equals(key)) {
                return mode;
            }
        }
        return ALWAYS;
    }

    public static LabelsMode of(int ordinal) {
        final LabelsMode[] modes = values();
        return (ordinal >= 0 && ordinal < modes.length) ? modes[ordinal] : ALWAYS;
    }

    boolean showsLabels() {
        return this == ALWAYS;
    }

}

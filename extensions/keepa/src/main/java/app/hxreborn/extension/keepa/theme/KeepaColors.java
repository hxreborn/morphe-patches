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
package app.hxreborn.extension.keepa.theme;

public final class KeepaColors {

    public final int card;

    public final int text;

    public final int muted;

    public final int accent;

    public final int border;

    public KeepaColors(boolean dark) {
        this.card = dark ? 0xFF1E293B : 0xFFFFFFFF;
        this.text = dark ? 0xFFF8FAFC : 0xFF1E293B;
        this.muted = dark ? 0xFF94A3B8 : 0xFF64748B;
        this.accent = dark ? 0xFF60A5FA : 0xFF3B82F6;
        this.border = dark ? 0xFF334155 : 0xFFE2E8F0;
    }

}

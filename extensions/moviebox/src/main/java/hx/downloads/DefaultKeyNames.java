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
package hx.downloads;

final class DefaultKeyNames {

    private final String holder;

    private final String instance;

    private final String method;

    DefaultKeyNames(String holder, String instance, String method) {
        this.holder = holder;
        this.instance = instance;
        this.method = method;
    }

    String holder() {
        return this.holder;
    }

    String instance() {
        return this.instance;
    }

    String method() {
        return this.method;
    }

}

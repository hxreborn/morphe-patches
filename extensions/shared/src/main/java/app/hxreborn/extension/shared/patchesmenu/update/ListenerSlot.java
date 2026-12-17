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
package app.hxreborn.extension.shared.patchesmenu.update;

final class ListenerSlot<T> {

    private volatile CheckListener<T> listener;

    void set(CheckListener<T> listener) {
        this.listener = listener;
    }

    void clear(CheckListener<T> owner) {
        if (this.listener == owner) {
            this.listener = null;
        }
    }

    void deliver(T result) {
        CheckListener<T> current = this.listener;
        if (current != null) {
            current.onCheckResult(result);
        }
    }

}

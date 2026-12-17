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
package app.hxreborn.extension.aliexpress.coins;

enum TaskScene {

    DOUBLE_11("974", "2E269290M9445GTGEDG4ON"), BLACK_FRIDAY("983", "2E269290M9445GTGEDG4ON"),
    COINS_UPDATE_26("944", "2E247188QJLF705B9VMWWJ"), DAILY("149", "2E247188QJLF705B9VMWWJ");

    final String id;

    final String asac;

    TaskScene(String id, String asac) {
        this.id = id;
        this.asac = asac;
    }

}

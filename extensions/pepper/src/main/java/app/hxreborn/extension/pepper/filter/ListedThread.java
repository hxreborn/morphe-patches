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
package app.hxreborn.extension.pepper.filter;

final class ListedThread {

    final String title;

    final String store;

    final String poster;

    final String category;

    final Double price;

    final Integer temperature;

    final boolean expired;

    final boolean local;

    final boolean discussion;

    ListedThread(String title, String store, String poster, String category, Double price, Integer temperature,
            boolean expired, boolean local, boolean discussion) {
        this.title = title;
        this.store = store;
        this.poster = poster;
        this.category = category;
        this.price = price;
        this.temperature = temperature;
        this.expired = expired;
        this.local = local;
        this.discussion = discussion;
    }

}

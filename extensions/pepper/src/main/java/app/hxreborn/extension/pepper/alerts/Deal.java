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
package app.hxreborn.extension.pepper.alerts;

final class Deal {

    private final String id;

    private final String title;

    private final String link;

    private final String price;

    Deal(String id, String title, String link, String price) {
        this.id = id;
        this.title = title;
        this.link = link;
        this.price = price;
    }

    String getId() {
        return this.id;
    }

    String getTitle() {
        return this.title;
    }

    String getLink() {
        return this.link;
    }

    String getPrice() {
        return this.price;
    }

}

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
package app.hxreborn.extension.pepper.layout;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class SampleDeal {

    static final List<SampleDeal> ALL = Collections.unmodifiableList(Arrays.asList(
            new SampleDeal("Wireless earbuds with charging case and 30 hours of battery life", "24.99€", "Sample Store",
                    "dealhunter", "152°", "18"),
            new SampleDeal("Stainless steel cookware set, 10 pieces, induction ready", "59.90€", "Home Shop",
                    "kitchenfan", "87°", "4")));

    final String title;

    final String price;

    final String merchant;

    final String poster;

    final String temperature;

    final String commentCount;

    private SampleDeal(String title, String price, String merchant, String poster, String temperature,
            String commentCount) {
        this.title = title;
        this.price = price;
        this.merchant = merchant;
        this.poster = poster;
        this.temperature = temperature;
        this.commentCount = commentCount;
    }

}

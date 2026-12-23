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
package app.hxreborn.extension.keepa.wishlist;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class WishlistLink {

    private static final String LINK_START = "(?<![A-Za-z0-9._~%/?#&=@-])(?i:https?://)?";

    private static final Pattern LIST_LINK = Pattern
        .compile(LINK_START + "(?i:www\\.)?(?i:amazon\\.([a-z.]+))/(?:-/[A-Za-z_-]+/)?"
                + "(?:hz/wishlist/ls|gp/registry/wishlist)/([A-Z0-9]{10,20})(?![A-Za-z0-9])");

    private static final Pattern SHORT_LINK = Pattern
        .compile(LINK_START + "(?i:amzn\\.(?:to|eu|asia)|a\\.co)/[A-Za-z0-9]");

    private WishlistLink() {
    }

    static Wishlist find(String text) {
        Matcher link = LIST_LINK.matcher(text);
        while (link.find()) {
            int domain = AmazonSite.domainOfTld(link.group(1).toLowerCase(Locale.ROOT));
            if (domain != 0) {
                return new Wishlist(domain, link.group(2), "", 0);
            }
        }
        return null;
    }

    static boolean hasShortLink(String text) {
        return SHORT_LINK.matcher(text).find();
    }

}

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

import java.util.Arrays;
import java.util.List;

final class AmazonSite {

    private static final String HOST_PREFIX = "www.amazon.";

    private static final List<String> TLDS = Arrays.asList("com", "co.uk", "de", "fr", "co.jp", "ca", "cn", "it", "es",
            "in", "com.mx", "com.br", "com.au", "nl");

    private AmazonSite() {
    }

    static int domainOf(String host) {
        if (host == null || !host.startsWith(HOST_PREFIX)) {
            return 0;
        }
        return domainOfTld(host.substring(HOST_PREFIX.length()));
    }

    static int domainOfTld(String tld) {
        return TLDS.indexOf(tld) + 1;
    }

    static String name(int domain) {
        return "amazon." + TLDS.get(domain - 1);
    }

    static String address(int domain, String path) {
        return "https://" + HOST_PREFIX + TLDS.get(domain - 1) + path;
    }

}

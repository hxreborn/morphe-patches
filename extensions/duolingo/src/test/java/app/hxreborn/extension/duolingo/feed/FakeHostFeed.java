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
package app.hxreborn.extension.duolingo.feed;

import java.util.ArrayList;
import java.util.List;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@SuppressWarnings({ "unused", "unchecked" })
@Implements(HostFeed.class)
public final class FakeHostFeed {

    static final String SUGGESTED = "/suggested";

    static final String FOLLOWED = "/followed";

    @Implementation
    public static Object mapItems(Object feedItems, FeedFilter transform) {
        List<Object> mapped = new ArrayList<>();
        for (Object item : (List<Object>) feedItems) {
            Object result = transform.invoke(item);
            if (result != null) {
                mapped.add(result);
            }
        }
        return mapped;
    }

    @Implementation
    public static Boolean isSuggested(Object item) {
        String post = (String) item;
        if (post.endsWith(SUGGESTED)) {
            return true;
        }
        return post.endsWith(FOLLOWED) ? false : null;
    }

}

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
package app.hxreborn.extension.patreon.feed;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.patreon.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public final class HomeFeedFilterTest {

    @Before
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void filterIsEnabledByDefault() {
        assertTrue(HomeFeedFilter.isEnabled());
    }

    @Test
    public void disabledFilterKeepsEveryItem() {
        PatchSettings.setEnabled(HomeFeedFilter.HIDE_RECOMMENDED_CREATORS, false);
        List<Object> items = Collections.singletonList(new Object());

        assertSame(items, HomeFeedFilter.removeNonMemberItems(new Object(), items));
        assertSame(items, HomeFeedFilter.removePostViewerItems(items));
        assertSame(items, HomeFeedFilter.removeExploreSections(items));
    }

    @Test
    public void postViewerFilterKeepsItemsWithoutPostIds() {
        HomeFeedFilter.recordViewedPost(new Object());
        List<Object> items = Collections.singletonList(new Object());

        assertSame(items, HomeFeedFilter.removePostViewerItems(items));
    }

    @Test
    public void itemStateOutsidePostViewerStays() {
        Object state = new Object();

        assertSame(state, HomeFeedFilter.removeNonMemberItemState(state, new Object(), new Object()));
    }

    @Test
    public void unpatchedQuipsKeepEveryItem() {
        List<Object> items = Collections.singletonList(new Object());

        assertSame(items, HomeFeedFilter.removeQuipCards(items));
    }

}

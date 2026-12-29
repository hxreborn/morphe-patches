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
package app.hxreborn.extension.protonmail.conversation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class MessageOrderTest {

    private static final List<String> OLDEST_FIRST = Collections
        .unmodifiableList(Arrays.asList("Monday", "Tuesday", "Wednesday"));

    private static final List<String> NEWEST_FIRST = Arrays.asList("Wednesday", "Tuesday", "Monday");

    private Context context;

    @Before
    public void useApplicationContext() {
        this.context = PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void untouchedSwitchKeepsTheAppsOrder() {
        assertAppOrderIsKept();
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void switchedOnReversesTheMessages() {
        MessageOrder.setNewestFirst(true);

        assertEquals(NEWEST_FIRST, MessageOrder.arrange(OLDEST_FIRST));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void newestIsTheTopMessageWhenReversed() {
        MessageOrder.setNewestFirst(true);

        assertEquals("Wednesday", MessageOrder.newest(NEWEST_FIRST));
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void switchedOffKeepsTheAppsOrder() {
        MessageOrder.setNewestFirst(true);
        MessageOrder.setNewestFirst(false);

        assertAppOrderIsKept();
    }

    @Test
    @Config(shadows = { PatchedBuild.Mail.class })
    public void clearedSettingsReturnToTheAppsOrder() {
        MessageOrder.setNewestFirst(true);
        this.context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();

        assertAppOrderIsKept();
    }

    @Test
    public void unpatchedBuildKeepsTheAppsOrder() {
        MessageOrder.setNewestFirst(true);

        assertAppOrderIsKept();
    }

    @Test
    public void emptyConversationHasNoNewestMessage() {
        assertNull(MessageOrder.newest(Collections.emptyList()));
    }

    private static void assertAppOrderIsKept() {
        assertSame(OLDEST_FIRST, MessageOrder.arrange(OLDEST_FIRST));
        assertEquals("Wednesday", MessageOrder.newest(OLDEST_FIRST));
    }

}

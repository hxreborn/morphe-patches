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
package app.hxreborn.extension.outlook.summarize;

import java.util.Arrays;
import java.util.Collections;

import android.app.Activity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.outlook.summarize.message.MessageRead;
import app.hxreborn.extension.outlook.summarize.message.MessageStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class OpenMessageTest {

    @Test
    public void unpatchedOpenMessageReadsAsEmpty() {
        // when
        MessageRead read = new OpenMessage(new Object(), Collections.emptyList()).read();

        // then
        assertEquals(MessageStatus.EMPTY, read.status());
    }

    @Test
    public void unpatchedOpenMessageOpensNoReply() {
        // given
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        boolean opened = new OpenMessage(new Object(), Collections.emptyList()).openReply(activity, "Thanks, Ana.");

        // then
        assertFalse(opened);
        assertNull(Shadows.shadowOf(activity).getNextStartedActivity());
    }

    @Test
    public void unpatchedOpenMessageOffersNoThread() {
        // given
        Object message = new Object();
        OpenMessage open = new OpenMessage(message, Arrays.asList(message, new Object()));

        // then
        assertFalse(open.hasThread());
        assertEquals(MessageStatus.EMPTY, open.readThread().status());
    }

}

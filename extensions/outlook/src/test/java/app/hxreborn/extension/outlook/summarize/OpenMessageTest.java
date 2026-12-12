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
package app.hxreborn.extension.outlook.summarize;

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
        MessageRead read = new OpenMessage(new Object()).read();

        // then
        assertEquals(MessageStatus.EMPTY, read.status());
    }

    @Test
    public void unpatchedOpenMessageOpensNoReply() {
        // given
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        boolean opened = new OpenMessage(new Object()).openReply(activity, "Thanks, Ana.");

        // then
        assertFalse(opened);
        assertNull(Shadows.shadowOf(activity).getNextStartedActivity());
    }

}

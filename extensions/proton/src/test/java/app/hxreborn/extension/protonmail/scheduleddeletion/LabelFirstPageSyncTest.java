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
package app.hxreborn.extension.protonmail.scheduleddeletion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLog;

@RunWith(RobolectricTestRunner.class)
public final class LabelFirstPageSyncTest {

    private static final String TAG = "ScheduledDeletion";

    @Test
    public void failedSyncIsLoggedWithoutThrowing() {
        // when
        LabelFirstPageSync.sync(new Object(), "label");

        // then
        final List<ShadowLog.LogItem> logs = ShadowLog.getLogsForTag(TAG);
        assertEquals(1, logs.size());
        assertEquals("Failed to sync the first page before deleting", logs.get(0).msg);
        assertNotNull(logs.get(0).throwable);
    }

}

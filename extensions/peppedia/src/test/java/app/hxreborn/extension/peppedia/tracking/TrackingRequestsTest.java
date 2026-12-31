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
package app.hxreborn.extension.peppedia.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class TrackingRequestsTest {

    @Test
    public void rejectsTrackingHosts() {
        assertEquals("", TrackingRequests.rejectTracking("https://us.i.posthog.com/batch/"));
        assertEquals("",
                TrackingRequests.rejectTracking("https://www.google-analytics.com/mp/collect?measurement_id=G-1"));
    }

    @Test
    public void keepsAppRequests() {
        String url = "https://pep-pedia.org/api/me/subscription?next=us.i.posthog.com";

        assertSame(url, TrackingRequests.rejectTracking(url));
    }

    @Test
    public void keepsMissingUrl() {
        assertNull(TrackingRequests.rejectTracking(null));
    }

}

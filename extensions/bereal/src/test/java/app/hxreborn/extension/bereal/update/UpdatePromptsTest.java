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
package app.hxreborn.extension.bereal.update;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class UpdatePromptsTest {

    @Test
    public void dropsLinksToTheBeRealStoreListing() {
        assertNull(UpdatePrompts.withoutStoreListing("https://play.google.com/store/apps/details?id=com.bereal.ft"));
        assertNull(UpdatePrompts
            .withoutStoreListing("https://play.google.com/store/apps/details?hl=es&id=com.bereal.ft&referrer=push"));
        assertNull(UpdatePrompts.withoutStoreListing("market://details?id=com.bereal.ft"));
    }

    @Test
    public void keepsEveryOtherLink() {
        assertKept("https://play.google.com/store/apps/details?id=com.example");
        assertKept("https://bere.al/en/blog?id=com.bereal.ft");
        assertKept("bereal://mainScreen?tab=Timeline");
        assertKept("mailto:help@bere.al");
        assertKept("market:details");
        assertKept("");
    }

    @Test
    public void missingLinkStaysMissing() {
        assertNull(UpdatePrompts.withoutStoreListing(null));
    }

    private static void assertKept(String link) {
        assertEquals(link, UpdatePrompts.withoutStoreListing(link));
    }

}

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
package app.hxreborn.extension.protonmail.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class MailListPartsTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void showsTheUnreadButtonAndPicturesUntilHidden() {
        assertFalse(MailListParts.isUnreadButtonHidden(false));
        assertFalse(MailListParts.isSenderPictureHidden(false));
    }

    @Test
    public void hidesTheUnreadButtonOnlyWhileItsFilterIsOff() {
        // given
        PatchSettings.setEnabled(MailListParts.UNREAD_BUTTON, true);

        // when
        assertTrue(MailListParts.isUnreadButtonHidden(false));
        assertFalse(MailListParts.isUnreadButtonHidden(true));
        assertFalse(MailListParts.isSenderPictureHidden(false));
    }

    @Test
    public void hidesPicturesOnlyWhileNothingIsBeingSelected() {
        // given
        PatchSettings.setEnabled(MailListParts.SENDER_PICTURES, true);

        // when
        assertTrue(MailListParts.isSenderPictureHidden(false));
        assertFalse(MailListParts.isSenderPictureHidden(true));
        assertFalse(MailListParts.isUnreadButtonHidden(false));
    }

}

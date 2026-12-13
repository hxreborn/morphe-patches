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
package app.hxreborn.extension.outlook.summarize.settings;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ProviderTextDialogTest {

    @Test
    public void blankAddressClearsTheBaseUrl() {
        // when
        boolean savable = ProviderTextDialog.isSavableAddress("   ");

        // then
        assertTrue(savable);
    }

    @Test
    public void slashAloneIsNotAnAddress() {
        // when
        boolean savable = ProviderTextDialog.isSavableAddress("/");

        // then
        assertFalse(savable);
    }

    @Test
    public void hostWithoutASchemeIsSavable() {
        // when
        boolean savable = ProviderTextDialog.isSavableAddress("api.example.com/v1");

        // then
        assertTrue(savable);
    }

}

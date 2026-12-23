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
package app.hxreborn.extension.deepseek.accounts;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class SavedAccountTest {

    @Test
    public void labelPrefersTheEmail() {
        Assert.assertEquals("a@example.com",
                SavedAccount.parse("{\"id\":\"a\",\"token\":\"t\",\"email\":\"a@example.com\"}").label);
    }

    @Test
    public void labelMasksAPhoneNumber() {
        Assert.assertEquals("138****5678",
                SavedAccount.parse("{\"id\":\"a\",\"token\":\"t\",\"mobile_number\":\"13812345678\"}").label);
    }

    @Test
    public void labelFallsBackToTheFirstProfile() {
        Assert.assertEquals("Ana", SavedAccount
            .parse("{\"id\":\"a\",\"token\":\"t\",\"id_profiles\":[{\"email\":null,\"name\":\"Ana\"}]}").label);
    }

    @Test
    public void rejectSessionsWithoutATokenOrAUsableId() {
        Assert.assertNull(SavedAccount.parse(null));
        Assert.assertNull(SavedAccount.parse("not json"));
        Assert.assertNull(SavedAccount.parse("{\"id\":\"a\"}"));
        Assert.assertNull(SavedAccount.parse("{\"id\":\"a\",\"token\":null}"));
        Assert.assertNull(SavedAccount.parse("{\"id\":\"../a\",\"token\":\"t\"}"));
    }

}

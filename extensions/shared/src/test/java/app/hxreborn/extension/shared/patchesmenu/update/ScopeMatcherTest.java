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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import org.junit.Assert;
import org.junit.Test;

public final class ScopeMatcherTest {

    private static final String SHA = "abc1234";

    private static CheckScope checkScope() {
        return new CheckScope("1.1.0", Collections.singletonList("Mail"), Collections.singletonList("Shared"),
                new HashSet<>(Arrays.asList("Known patch")), true);
    }

    @Test
    public void appPatchScopePutsThePatchNameInScopeAndCapitalizesTheText() {
        ChangeEntry entry = ScopeMatcher.match("**Mail - Patches menu:** skip restart prompt", ChangeType.FIX, SHA,
                checkScope());

        Assert.assertEquals("Patches menu", entry.scope);
        Assert.assertEquals("Skip restart prompt", entry.text);
        Assert.assertEquals(SHA, entry.sha);
    }

    @Test
    public void familyPatchScopePutsThePatchNameInScope() {
        ChangeEntry entry = ScopeMatcher.match("**Shared - Known patch:** keep it", ChangeType.NEW, SHA, checkScope());

        Assert.assertEquals("Known patch", entry.scope);
        Assert.assertEquals("Keep it", entry.text);
    }

    @Test
    public void appLevelEntryHasNoScope() {
        ChangeEntry entry = ScopeMatcher.match("**Mail:** stop crash on launch", ChangeType.FIX, SHA, checkScope());

        Assert.assertNull(entry.scope);
        Assert.assertEquals("Stop crash on launch", entry.text);
    }

    @Test
    public void bumpEntryHasNoScope() {
        ChangeEntry entry = ScopeMatcher.match("**Mail:** add support for `2.0.1`", ChangeType.BUMP, SHA, checkScope());

        Assert.assertNull(entry.scope);
        Assert.assertEquals("Mail 2.0.1", entry.text);
    }

}

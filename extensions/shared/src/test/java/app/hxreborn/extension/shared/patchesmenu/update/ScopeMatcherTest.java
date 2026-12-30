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
package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import org.junit.Assert;
import org.junit.Test;

public final class ScopeMatcherTest {

    private static final String SHA = "abc1234";

    private static CheckScope checkScope() {
        return new CheckScope("1.1.0", "Mail", Collections.singletonList("Mail"), Collections.singletonList("Shared"),
                new HashSet<>(Arrays.asList("Known patch")), true);
    }

    private static CheckScope protonScope(String app, String patch) {
        return new CheckScope("1.1.0", app, Collections.singletonList(app), Arrays.asList("Shared", "Proton"),
                Collections.singleton(patch), true);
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
        Assert.assertEquals("Add support for 2.0.1", entry.text);
    }

    @Test
    public void bareFamilyEntryReachesEveryAppOfTheFamily() {
        CheckScope checkScope = new CheckScope("1.1.0", "mydealz", Collections.singletonList("mydealz"),
                Arrays.asList("Shared", "Pepper"), new HashSet<String>(), true);

        ChangeEntry entry = ScopeMatcher.match("**Pepper:** fix the deal list crash", ChangeType.FIX, SHA, checkScope);

        Assert.assertNull(entry.scope);
        Assert.assertEquals("Fix the deal list crash", entry.text);
    }

    @Test
    public void appsInAFamilyScopeKeepThePatchNameForAppsWithThePatch() {
        String entry = "**Proton Pass / Proton VPN, Proton - Known patch:** keep it";

        ChangeEntry change = ScopeMatcher.match(entry, ChangeType.NEW, SHA, protonScope("Proton VPN", "Known patch"));

        Assert.assertEquals("Known patch", change.scope);
        Assert.assertEquals("Keep it", change.text);
        Assert.assertNull(ScopeMatcher.match(entry, ChangeType.NEW, SHA, protonScope("Proton Mail", "Other patch")));
    }

    @Test
    public void appsInAFamilyScopeDoNotReachAnotherAppWithThePatch() {
        ChangeEntry entry = ScopeMatcher.match("**Proton Pass / Proton VPN, Proton - Known patch:** keep it",
                ChangeType.NEW, SHA, checkScope());

        Assert.assertNull(entry);
    }

    @Test
    public void bareSharedEntryDoesNotMatch() {
        ChangeEntry entry = ScopeMatcher.match("**Shared:** tidy the menu", ChangeType.FIX, SHA, checkScope());

        Assert.assertNull(entry);
    }

    @Test
    public void supportLineKeepsEveryVersionItNames() {
        CheckScope checkScope = new CheckScope("1.1.0", "Proton Mail", Collections.singletonList("Proton Mail"),
                Collections.<String>emptyList(), new HashSet<String>(), true);

        ChangeEntry entry = ScopeMatcher.match("**Proton Mail:** add support for `7.12.4` and `7.12.11`",
                ChangeType.BUMP, SHA, checkScope);

        Assert.assertEquals("Add support for 7.12.4 and 7.12.11", entry.text);
    }

    @Test
    public void supportLineWithABareCommaListKeepsEveryVersion() {
        CheckScope checkScope = new CheckScope("1.1.0", "DWG FastView", Collections.singletonList("DWG FastView"),
                Collections.<String>emptyList(), new HashSet<String>(), true);

        ChangeEntry entry = ScopeMatcher.match("**DWG FastView:** add support for 5.19.4, 5.20.0 and 5.21.0",
                ChangeType.BUMP, SHA, checkScope);

        Assert.assertEquals("Add support for 5.19.4, 5.20.0 and 5.21.0", entry.text);
    }

    @Test
    public void supportLineIsShownAsWrittenWithoutCodeMarks() {
        Assert.assertEquals("Add support for the F-Droid build of 1.43.0",
                supportText("add support for the F-Droid build of `1.43.0`"));
        Assert.assertEquals("Add support for Android V1.79.5", supportText("add support for `Android V1.79.5`"));
        Assert.assertEquals("Add support for v7.11.1-Build-1-gms-release",
                supportText("add support for `v7.11.1-Build-1-gms-release`"));
        Assert.assertEquals("Add experimental support for 2.3", supportText("add experimental support for `2.3`"));
        Assert.assertEquals("Add support for 2.1.3 build 158", supportText("add support for `2.1.3` build 158"));
    }

    @Test
    public void familySupportLineDoesNotNameTheFamily() {
        ChangeEntry entry = ScopeMatcher.match("**Proton:** add support for `5.20.39.0` and `5.20.57.0`",
                ChangeType.BUMP, SHA, protonScope("Proton VPN", "Known patch"));

        Assert.assertNull(entry.scope);
        Assert.assertEquals("Add support for 5.20.39.0 and 5.20.57.0", entry.text);
    }

    private static String supportText(String text) {
        return ScopeMatcher.match("**Mail:** " + text, ChangeType.BUMP, SHA, checkScope()).text;
    }

}

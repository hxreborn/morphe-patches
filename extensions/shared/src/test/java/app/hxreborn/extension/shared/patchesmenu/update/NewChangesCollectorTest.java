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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class NewChangesCollectorTest {

    private static final String REPOSITORY = "https://github.com/hxreborn/morphe-patches";

    private static final String SHA_PADDING = "000000000000000000000000000000000";

    private static final String STABLE_CHANGELOG = "changelog-1.95.0.txt";

    private static final String STABLE_RELEASE = "1.95.0";

    @Test
    public void realExcerptYieldsTheLineForTheNewestVersionOnly() throws IOException {
        List<ChangeEntry> changes = readExcerpt("1.95.0-dev.17", "1.95.0-dev.18", checkScope("Proton VPN"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals(ChangeType.FIX, changes.get(0).type);
        Assert.assertEquals("Unlock NetShield", changes.get(0).scope);
        Assert.assertEquals("Show blocked ad and tracker counts", changes.get(0).text);
    }

    @Test
    public void realExcerptCountsACommitOnceAcrossDevAndStableSections() throws IOException {
        List<ChangeEntry> changes = readExcerpt("1.93.0", "1.94.0", checkScope("Proton Pass"));

        Assert.assertEquals(1, occurrences(changes, "Floating navigation bar", "Use the shared glass bar"));
    }

    @Test
    public void realExcerptSkipsHeadingsNewerThanTheLiveVersion() throws IOException {
        List<ChangeEntry> changes = readExcerpt("1.94.0", "1.95.0-dev.2", checkScope("Proton"));

        Assert.assertEquals(1, occurrences(changes, "Floating navigation bar", "Unclip the glass shadow"));
        Assert.assertEquals(0, occurrences(changes, "Floating navigation bar", "Pass side taps to the page"));
    }

    @Test
    public void realExcerptStopsAtTheInstalledVersion() throws IOException {
        List<ChangeEntry> changes = readExcerpt("1.95.0-dev.3", "1.95.0-dev.18", checkScope("Proton"));

        Assert.assertEquals(1, occurrences(changes, "Floating navigation bar", "Say blur needs Android 12"));
        Assert.assertEquals(0, occurrences(changes, "Floating navigation bar", "Pass side taps to the page"));
    }

    @Test
    public void realExcerptMatchesFamilyScopesOnlyForKnownPatchNames() throws IOException {
        CheckScope checkScope = new CheckScope("1.95.0-dev.16", "Proton Mail", Collections.singletonList("Proton Mail"),
                Arrays.asList("Shared", "Proton"), Collections.singleton("Floating navigation bar"), true);

        List<ChangeEntry> changes = readExcerpt("1.95.0-dev.16", "1.95.0-dev.18", checkScope);

        Assert.assertEquals(2, changes.size());
        Assert.assertEquals(1, occurrences(changes, "Floating navigation bar", "Say blur needs Android 12"));
        Assert.assertEquals(1, occurrences(changes, "Floating navigation bar", "Blur the bar on Android 12 and 13"));
    }

    @Test
    public void realExcerptShowsSupportLinesAsSentences() throws IOException {
        List<ChangeEntry> changes = readExcerpt("1.93.0", "1.94.0", checkScope("Albo"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals(ChangeType.BUMP, changes.get(0).type);
        Assert.assertNull(changes.get(0).scope);
        Assert.assertEquals("Add support for 1.28.2", changes.get(0).text);
    }

    @Test
    public void supportLineWithoutBackticksKeepsTheVersion() throws IOException {
        List<ChangeEntry> changes = readExcerpt("1.93.0", "1.94.0", checkScope("LingoDeer"));

        Assert.assertNull(changes.get(0).scope);
        Assert.assertEquals("Add support for 2.99.426", changes.get(0).text);
    }

    @Test
    public void patchScopeGivesPatchNameAndText() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### New Features", "",
                entry("Mail - Dark mode", "follow the system", "abc1234"));

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals(ChangeType.NEW, changes.get(0).type);
        Assert.assertEquals("Dark mode", changes.get(0).scope);
        Assert.assertEquals("Follow the system", changes.get(0).text);
    }

    @Test
    public void bareAppScopeCapitalizesTheText() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Mail", "stop crash on launch", "abc1234"));

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertEquals("Stop crash on launch", changes.get(0).text);
    }

    @Test
    public void similarAppNameDoesNotMatch() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Mail Pro - Patch", "text", "abc1234"), entry("Mailbox", "text", "abc1235"));

        Assert.assertTrue(read(text, "1.1.0", "1.2.0", checkScope("Mail")).isEmpty());
    }

    @Test
    public void familyScopeNeedsAKnownPatchName() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Shared - Known patch", "kept", "abc1234"), entry("Shared - Other patch", "dropped", "abc1235"),
                entry("Shared", "bare family", "abc1236"));
        CheckScope checkScope = new CheckScope("1.1.0", "Mail", Collections.singletonList("Mail"),
                Collections.singletonList("Shared"), Collections.singleton("Known patch"), true);

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope);

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals("Known patch", changes.get(0).scope);
        Assert.assertEquals("Kept", changes.get(0).text);
    }

    @Test
    public void appsLineUnderASharedEntryAddsNoChange() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### New Features", "",
                entry("Shared - Patches menu", "slide between pages", "abc1234"), "  * Mail and Pepper");
        CheckScope checkScope = new CheckScope("1.1.0", "Mail", Collections.singletonList("Mail"),
                Collections.singletonList("Shared"), Collections.singleton("Patches menu"), true);

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope);

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals("Patches menu", changes.get(0).scope);
        Assert.assertEquals("Slide between pages", changes.get(0).text);
    }

    @Test
    public void multiScopeLineMatchesThroughAnyScope() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Pepper - Menu, Mail - Menu", "align rows", "abc1234"));

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals("Menu", changes.get(0).scope);
        Assert.assertEquals("Align rows", changes.get(0).text);
    }

    @Test
    public void multiScopeLineWithoutAnyMatchIsDropped() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Pepper - Menu, Showly - Menu", "align rows", "abc1234"));

        Assert.assertTrue(read(text, "1.1.0", "1.2.0", checkScope("Mail")).isEmpty());
    }

    @Test
    public void sameShaInDevAndStableSectionsCountsOnce() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "", entry("Mail - Menu", "align", "abc1234"),
                "", "## [1.2.0-dev.2](x) (d)", "", "### Bug Fixes", "", entry("Mail - Menu", "align", "abc1234"), "",
                "## [1.2.0-dev.1](x) (d)", "", "### Bug Fixes", "", entry("Mail - Menu", "align", "abc1234"));

        Assert.assertEquals(1, read(text, "1.1.0", "1.2.0", checkScope("Mail")).size());
    }

    @Test
    public void entriesWithoutACommitLinkAreAllKept() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "", "* **Mail - Menu:** first",
                "* **Mail - Menu:** first");

        Assert.assertEquals(2, read(text, "1.1.0", "1.2.0", checkScope("Mail")).size());
    }

    @Test
    public void closesPartIsDroppedFromTheText() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Mail - Menu", "align rows", "abc1234") + ", closes [#12](" + REPOSITORY + "/issues/12), [#13]("
                        + REPOSITORY + "/issues/13)");

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertEquals("Menu", changes.get(0).scope);
        Assert.assertEquals("Align rows", changes.get(0).text);
    }

    @Test
    public void realEntryWithAnIssueLinkShowsOnlyTheTextAndKeepsTheCommit() throws IOException {
        ChangeEntry change = realChange("DeepSeek",
                "* **DeepSeek, DSeek:** add Russian translation ([#1740](" + REPOSITORY + "/issues/1740)) ([f28b292]("
                        + REPOSITORY + "/commit/f28b2929f2971c370af5027bfca5a0466da401b5))");

        Assert.assertEquals("Add Russian translation", change.text);
        Assert.assertEquals("f28b2929f2971c370af5027bfca5a0466da401b5", change.sha);
    }

    @Test
    public void entryWithSeveralIssueLinksShowsOnlyTheText() throws IOException {
        String issues = " ([#1736](" + REPOSITORY + "/issues/1736), [#1740](" + REPOSITORY + "/issues/1740)) ([#1751]("
                + REPOSITORY + "/issues/1751))";

        Assert.assertEquals("Show toast after each browse task",
                realChange("AliExpress", entry("AliExpress - Collect daily coins",
                        "show toast after each browse task" + issues, "dd4256b")).text);
        Assert.assertEquals("Show toast after each browse task", realChange("AliExpress",
                "* **AliExpress - Collect daily coins:** show toast after each browse task" + issues).text);
    }

    @Test
    public void realEntryClosingSeveralIssuesShowsOnlyTheText() throws IOException {
        ChangeEntry change = realChange("Proton VPN",
                "* **Proton VPN:** remove Frosted glass ([cc7a5ff](" + REPOSITORY
                        + "/commit/cc7a5ff7b98e1a87fd3a4665474ba99dd990c169)), closes [#713](" + REPOSITORY
                        + "/issues/713) [#765](" + REPOSITORY + "/issues/765)");

        Assert.assertEquals("Remove Frosted glass", change.text);
        Assert.assertEquals("cc7a5ff7b98e1a87fd3a4665474ba99dd990c169", change.sha);
    }

    @Test
    public void realSentenceWithAHashtagLinkKeepsTheHashtag() throws IOException {
        Assert.assertEquals("Replace #tags on Receive tab",
                realChange("LocalSend",
                        "* **LocalSend - Show full IP addresses:** replace [#tags](" + REPOSITORY
                                + "/issues/tags) on Receive tab ([a1f4aef](" + REPOSITORY
                                + "/commit/a1f4aef1fa195decf2d8e445fd666f0cdb10e486))").text);
    }

    private static ChangeEntry realChange(String app, String line) throws IOException {
        List<ChangeEntry> changes = read(changelog("## [1.2.0](x) (d)", "", "### New Features", "", line), "1.1.0",
                "1.2.0", checkScope(app));
        Assert.assertEquals(1, changes.size());
        return changes.get(0);
    }

    @Test
    public void refsPartIsDroppedFromTheText() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Mail - Menu", "align rows", "abc1234") + ", refs [#12](" + REPOSITORY + "/issues/12)");

        List<ChangeEntry> changes = read(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertEquals("Menu", changes.get(0).scope);
        Assert.assertEquals("Align rows", changes.get(0).text);
    }

    @Test
    public void entryWithoutScopeNeverMatches() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                "* leave unselected Mail patches alone ([abc1234](" + REPOSITORY + "/commit/abc1234" + SHA_PADDING
                        + "))");

        Assert.assertTrue(read(text, "1.1.0", "1.2.0", checkScope("Mail")).isEmpty());
    }

    @Test
    public void improvementsSectionUsesTheFixKind() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Improvements", "",
                entry("Mail - Menu", "smoother", "abc1234"));

        Assert.assertEquals(ChangeType.FIX, read(text, "1.1.0", "1.2.0", checkScope("Mail")).get(0).type);
    }

    @Test
    public void unknownSectionIsIgnored() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### BREAKING CHANGES", "",
                entry("Mail - Menu", "smoother", "abc1234"));

        Assert.assertTrue(read(text, "1.1.0", "1.2.0", checkScope("Mail")).isEmpty());
    }

    @Test
    public void entryUnderAnUnknownSectionCountsAsAChange() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### BREAKING CHANGES", "",
                entry("Other - Menu", "smoother", "abc1234"));

        NewChanges changes = readChanges(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertTrue(changes.anyChange);
        Assert.assertTrue(changes.appChanges.isEmpty());
    }

    @Test
    public void entryBeforeTheFirstSectionCountsAsAChange() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", entry("Other - Menu", "smoother", "abc1234"));

        NewChanges changes = readChanges(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertTrue(changes.anyChange);
        Assert.assertTrue(changes.appChanges.isEmpty());
    }

    @Test
    public void entryOutsideTheWindowDoesNotCountAsAChange() throws IOException {
        String text = changelog("## [1.3.0](x) (d)", "", "### BREAKING CHANGES", "",
                entry("Other - Menu", "smoother", "abc1234"), "", "## [1.2.0](x) (d)", "");

        NewChanges changes = readChanges(text, "1.1.0", "1.2.0", checkScope("Mail"));

        Assert.assertFalse(changes.anyChange);
    }

    @Test
    public void majorHeadingWithASingleHashIsRead() throws IOException {
        String text = changelog("# [2.0.0](x) (d)", "", "### New Features", "",
                entry("Mail - Menu", "rewrite", "abc1234"), "", "## [1.9.0](x) (d)", "", "### New Features", "",
                entry("Mail - Old", "old", "abc1235"));

        List<ChangeEntry> changes = read(text, "1.9.0", "2.0.0", checkScope("Mail"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals("Menu", changes.get(0).scope);
        Assert.assertEquals("Rewrite", changes.get(0).text);
    }

    @Test
    public void installedVersionMissingStillStopsAtTheFirstOlderHeading() throws IOException {
        String text = changelog("## [1.2.0-dev.9](x) (d)", "", "### Bug Fixes", "",
                entry("Mail - New", "newer", "abc1234"), "", "## [1.2.0-dev.7](x) (d)", "", "### Bug Fixes", "",
                entry("Mail - Old", "older", "abc1235"));

        List<ChangeEntry> changes = read(text, "1.2.0-dev.8", "1.2.0-dev.9", checkScope("Mail"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals("New", changes.get(0).scope);
        Assert.assertEquals("Newer", changes.get(0).text);
    }

    @Test
    public void stableReleaseOfTheInstalledPreReleaseHasNoNewChanges() throws IOException {
        NewChanges mail = readStableRelease("1.95.0-dev.18", mailScope());
        NewChanges vpn = readStableRelease("1.95.0-dev.18", checkScope("Proton VPN"));

        Assert.assertTrue(mail.appChanges.isEmpty());
        Assert.assertFalse(mail.anyChange);
        Assert.assertTrue(vpn.appChanges.isEmpty());
        Assert.assertFalse(vpn.anyChange);
    }

    @Test
    public void stableReleaseListsOnlyThePreReleasesAfterTheInstalledOne() throws IOException {
        NewChanges pepper = readStableRelease("1.95.0-dev.10", checkScope("Pepper"));
        NewChanges moviebox = readStableRelease("1.95.0-dev.10", checkScope("MovieBox"));

        Assert.assertEquals(1,
                occurrences(pepper.appChanges, "Disable browsing history", "Keep working across app updates"));
        Assert.assertEquals(0, occurrences(moviebox.appChanges, "Unlock premium", "Stop signing users out"));
        Assert.assertTrue(moviebox.anyChange);
    }

    @Test
    public void earlierCycleSkipsThePreReleasesAlreadyInstalled() throws IOException {
        List<ChangeEntry> changes = readStableRelease("1.94.0-dev.5", familyScope("Pepper", "Patches menu",
                "Floating navigation bar", "Material 3 switches", "Disable browsing history")).appChanges;

        Assert.assertEquals(1, occurrences(changes, "Disable browsing history", "Keep working across app updates"));
        Assert.assertEquals(1, occurrences(changes, "Patches menu", "Restyle the patches menu in Material 3"));
        Assert.assertEquals(1, occurrences(changes, "Floating navigation bar", "Fill the strip behind the bar"));
        Assert.assertEquals(0, occurrences(changes, "Material 3 switches", "Keep thumbs inside tracks"));
    }

    @Test
    public void preReleasesUnderAnEarlierVersionNumberAreInstalledToo() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Updated App Support", "",
                entry("Mail", "add support for `2.0`", "abc1234"), entry("Mail - Menu", "align", "def5678"), "",
                "## [1.2.0-dev.1](x) (d)", "", "### Bug Fixes", "", entry("Mail - Menu", "scroll", "abc1235"), "",
                "## [1.1.1-dev.1](x) (d)", "", "### Updated App Support", "",
                entry("Mail", "add support for `2.0`", "abc1234"), "", "## [1.1.0](x) (d)", "");

        List<ChangeEntry> changes = read(text, "1.2.0-dev.1", "1.2.0", checkScope("Mail"));

        Assert.assertEquals(1, changes.size());
        Assert.assertEquals("Align", changes.get(0).text);
    }

    @Test
    public void commitOnlyInTheStableSectionIsKept() throws IOException {
        String text = changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "", entry("Mail - Menu", "align", "abc1234"),
                entry("Mail - Menu", "hotfix on main", "def5678"), "", "## [1.2.0-dev.2](x) (d)", "", "### Bug Fixes",
                "", entry("Mail - Menu", "align", "abc1234"), "", "## [1.1.0](x) (d)", "");

        NewChanges changes = readChanges(text, "1.2.0-dev.2", "1.2.0", checkScope("Mail"));

        Assert.assertEquals(1, changes.appChanges.size());
        Assert.assertEquals("Menu", changes.appChanges.get(0).scope);
        Assert.assertEquals("Hotfix on main", changes.appChanges.get(0).text);
    }

    @Test
    public void menuKitLinesCountForTheAppAndOtherFamilyPatchesDoNot() throws IOException {
        List<ChangeEntry> menu = readStableRelease("1.95.0-dev.5", mailScope()).appChanges;
        NewChanges bar = readResource(STABLE_CHANGELOG, "1.94.0-dev.5", "1.94.0-dev.6", mailScope());

        Assert.assertEquals(1, occurrences(menu, "Patches menu", "Skip restart prompt after empty reset"));
        Assert.assertEquals(1, occurrences(menu, "Patches menu", "Skip the restart prompt after an empty reset"));
        Assert.assertTrue(bar.appChanges.isEmpty());
        Assert.assertTrue(bar.anyChange);
    }

    @Test
    public void readEndsAtTheStopHeadingWithoutConsumingTheRest() throws IOException {
        StringBuilder text = new StringBuilder(changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "",
                entry("Mail - Menu", "align", "abc1234"), "", "## [1.1.0](x) (d)", ""));
        for (int line = 0; line < 4000; line++) {
            text.append("* **Mail - Old:** padding padding padding padding\n");
        }
        CountingStream stream = new CountingStream(text.toString());

        List<ChangeEntry> changes = read(stream, BundleVersion.parse("1.1.0"), BundleVersion.parse("1.2.0"),
                checkScope("Mail")).appChanges;

        Assert.assertEquals(1, changes.size());
        Assert.assertTrue(stream.closed);
        Assert.assertTrue(stream.consumed < text.length() / 2);
    }

    @Test
    public void firstLineThatIsNotAVersionHeadingIsInvalid() throws IOException {
        Assert.assertNull(read("<!DOCTYPE html>\n<html>", "1.1.0", "1.2.0", checkScope("Mail")));
        Assert.assertNull(read("", "1.1.0", "1.2.0", checkScope("Mail")));
        Assert.assertNull(read("# Changelog\n\n## [1.2.0](x) (d)", "1.1.0", "1.2.0", checkScope("Mail")));
    }

    @Test
    public void firstHeadingWithoutAVersionIsInvalid() throws IOException {
        Assert.assertNull(read("## [Unreleased](x)\n", "1.1.0", "1.2.0", checkScope("Mail")));
    }

    @Test
    public void byteOrderMarkBeforeTheFirstHeadingIsAccepted() throws IOException {
        String text = "\uFEFF"
                + changelog("## [1.2.0](x) (d)", "", "### Bug Fixes", "", entry("Mail - Menu", "align", "abc1234"));

        Assert.assertEquals(1, read(text, "1.1.0", "1.2.0", checkScope("Mail")).size());
    }

    @Test
    public void streamFailureMidReadPropagates() {
        InputStream broken = new InputStream() {
            private final byte[] head = "## [1.2.0](x) (d)\n\n### Bug Fixes\n\n".getBytes(StandardCharsets.UTF_8);

            private int position;

            @Override
            public int read() throws IOException {
                if (this.position >= this.head.length) {
                    throw new IOException("connection reset");
                }
                return this.head[this.position++];
            }
        };

        try {
            read(broken, BundleVersion.parse("1.1.0"), BundleVersion.parse("1.2.0"), checkScope("Mail"));
            Assert.fail("expected an IOException");
        } catch (IOException ex) {
            Assert.assertEquals("connection reset", ex.getMessage());
        }
    }

    @Test
    public void sizeCapAbortsALongBody() {
        StringBuilder text = new StringBuilder("## [1.2.0](x) (d)\n\n### Bug Fixes\n\n");
        for (int line = 0; line < 2000; line++) {
            text.append("* **Mail - Old:** padding padding padding padding\n");
        }
        InputStream capped = new CappedInputStream(new ByteArrayInputStream(bytes(text.toString())), 1024,
                new FakeClock(), Long.MAX_VALUE);

        try {
            read(capped, BundleVersion.parse("1.1.0"), BundleVersion.parse("1.2.0"), checkScope("Mail"));
            Assert.fail("expected an IOException");
        } catch (IOException ex) {
            Assert.assertNotNull(ex.getMessage());
        }
    }

    private static NewChanges read(InputStream stream, BundleVersion installed, BundleVersion live,
            CheckScope checkScope) throws IOException {
        NewChangesCollector collector = new NewChangesCollector(installed, live, checkScope);
        return ChangelogParser.parse(stream, collector) ? collector.result() : null;
    }

    @Test
    public void supportLineOfTheBaseAppIsNoNewChangeForItsVariant() throws IOException {
        String text = "## [1.114.0-dev.1](x)\n\n### Updated App Support\n\n* **Proton VPN:** add support for `2.0`\n\n"
                + "## [1.113.0](x)\n";
        CheckScope variantScope = new CheckScope("1.113.0", "Proton VPN (F-Droid)",
                Arrays.asList("Proton VPN", "Proton VPN (F-Droid)"), Arrays.asList("Shared", "Proton"),
                new HashSet<String>(), true);

        Assert.assertEquals(0, read(text, "1.113.0", "1.114.0-dev.1", variantScope).size());
        Assert.assertEquals(1, read(text, "1.113.0", "1.114.0-dev.1", checkScope("Proton VPN")).size());
    }

    private static CheckScope checkScope(String appScope) {
        return new CheckScope("0.0.0", appScope, Collections.singletonList(appScope), Collections.<String>emptyList(),
                new HashSet<String>(), true);
    }

    private static List<ChangeEntry> readExcerpt(String installed, String live, CheckScope checkScope)
            throws IOException {
        return readResource("changelog-excerpt.txt", installed, live, checkScope).appChanges;
    }

    private static List<ChangeEntry> read(String text, String installed, String live, CheckScope checkScope)
            throws IOException {
        NewChanges changes = readChanges(text, installed, live, checkScope);
        return (changes != null) ? changes.appChanges : null;
    }

    private static NewChanges readChanges(String text, String installed, String live, CheckScope checkScope)
            throws IOException {
        return read(new ByteArrayInputStream(bytes(text)), BundleVersion.parse(installed), BundleVersion.parse(live),
                checkScope);
    }

    private static NewChanges readResource(String name, String installed, String live, CheckScope checkScope)
            throws IOException {
        InputStream stream = NewChangesCollectorTest.class.getResourceAsStream(name);
        Assert.assertNotNull(stream);
        NewChanges changes = read(stream, BundleVersion.parse(installed), BundleVersion.parse(live), checkScope);
        Assert.assertNotNull(changes);
        return changes;
    }

    private static NewChanges readStableRelease(String installed, CheckScope checkScope) throws IOException {
        return readResource(STABLE_CHANGELOG, installed, STABLE_RELEASE, checkScope);
    }

    private static CheckScope mailScope() {
        return new CheckScope("0.0.0", "Proton Mail", Collections.singletonList("Proton Mail"),
                Arrays.asList("Shared", "Proton"), new HashSet<>(Arrays.asList("AMOLED dark theme", "Patches menu")),
                true);
    }

    private static CheckScope familyScope(String appScope, String... patchNames) {
        return new CheckScope("0.0.0", appScope, Collections.singletonList(appScope), Arrays.asList("Shared", appScope),
                new HashSet<>(Arrays.asList(patchNames)), true);
    }

    private static int occurrences(List<ChangeEntry> changes, String scope, String text) {
        int count = 0;
        for (ChangeEntry change : changes) {
            if (scope.equals(change.scope) && change.text.equals(text)) {
                count++;
            }
        }
        return count;
    }

    private static String entry(String scope, String text, String shortSha) {
        return "* **" + scope + ":** " + text + " ([" + shortSha + "](" + REPOSITORY + "/commit/" + shortSha
                + SHA_PADDING + "))";
    }

    private static String changelog(String... lines) {
        List<String> all = new ArrayList<>(Arrays.asList(lines));
        StringBuilder text = new StringBuilder();
        for (String line : all) {
            text.append(line).append('\n');
        }
        return text.toString();
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static final class CountingStream extends ByteArrayInputStream {

        private boolean closed;

        private int consumed;

        CountingStream(String text) {
            super(bytes(text));
        }

        @Override
        public synchronized int read(byte[] buffer, int offset, int length) {
            int read = super.read(buffer, offset, length);
            if (read > 0) {
                this.consumed += read;
            }
            return read;
        }

        @Override
        public void close() throws IOException {
            this.closed = true;
            super.close();
        }

    }

}

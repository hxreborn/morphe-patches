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

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class ReleaseHistoryCollectorTest {

    private static final String REPOSITORY = "https://github.com/hxreborn/morphe-patches";

    private static final String STABLE_AND_DEV = "changelog-1.95.0.txt";

    private static final String DEV_ONLY = "changelog-excerpt.txt";

    private static final String[] SIBLING_APPS = { "Proton Pass", "Proton Pass (F-Droid)", "Proton VPN",
            "Proton VPN (F-Droid)", "RedReader", "RedReader Alpha", "DeepSeek", "DSeek", "Pepper", "Pepper NL" };

    private static final int KIBIBYTE = 1024;

    private static final int FILLER_LINES_PER_VERSION = 400;

    @Test
    public void realStableAndDevSectionsGroupUnderTheirBaseVersion() throws IOException {
        List<ChangelogRelease> releases = readResource(STABLE_AND_DEV, protonScope());

        Assert.assertEquals(2, releases.size());
        Assert.assertEquals("1.95.0", releases.get(0).baseVersion);
        Assert.assertEquals("2026-12-02", releases.get(0).date);
        Assert.assertEquals(19, releases.get(0).headingVersions.size());
        Assert.assertEquals("1.95.0", releases.get(0).headingVersions.get(0));
        Assert.assertEquals("1.94.0", releases.get(1).baseVersion);
        Assert.assertEquals("2026-12-01", releases.get(1).date);
        Assert.assertEquals(13, releases.get(1).headingVersions.size());
    }

    @Test
    public void realStableAndDevSectionsCountACommitOnce() throws IOException {
        List<ChangelogRelease> releases = readResource(STABLE_AND_DEV, protonScope());

        Assert.assertEquals(6, releases.get(0).changes.size());
        Assert.assertEquals(1, releases.get(1).changes.size());
        Assert.assertEquals(ChangeType.NEW, releases.get(1).changes.get(0).type);
        Assert.assertEquals("Patches menu", releases.get(1).changes.get(0).scope);
        Assert.assertEquals("Restyle the menu in Material 3", releases.get(1).changes.get(0).text);
        Set<String> texts = new HashSet<>();
        for (ChangelogRelease release : releases) {
            for (ChangeEntry change : release.changes) {
                Assert.assertTrue(change.text, texts.add(change.scope + change.text));
            }
        }
    }

    @Test
    public void realDevSectionsWithoutAStableHeadingStillGroup() throws IOException {
        List<ChangelogRelease> releases = readResource(DEV_ONLY, protonScope());

        Assert.assertEquals("1.95.0", releases.get(0).baseVersion);
        Assert.assertEquals(18, releases.get(0).headingVersions.size());
        Assert.assertEquals("1.95.0-dev.18", releases.get(0).headingVersions.get(0));
        Assert.assertEquals(6, releases.get(0).changes.size());
    }

    @Test
    public void versionsWithoutChangesForTheAppAreNotListed() throws IOException {
        List<ChangelogRelease> releases = readResource(STABLE_AND_DEV, protonScope("Unknown App"));

        Assert.assertTrue(releases.isEmpty());
    }

    @Test
    public void installedMarkFollowsAnExactHeadingVersion() throws IOException {
        List<ChangelogRelease> releases = readResource(STABLE_AND_DEV, protonScope());

        Assert.assertTrue(marked(releases.get(0), "1.95.0").installed);
        Assert.assertFalse(marked(releases.get(1), "1.95.0").installed);
        Assert.assertTrue(marked(releases.get(1), "1.94.0").installed);
        Assert.assertFalse(marked(releases.get(0), "1.95.0-dev.99").installed);
        Assert.assertFalse(marked(releases.get(1), "1.94.1").installed);
    }

    @Test
    public void installedMarkIsAbsentWhenANewerHeadingOfTheGroupExists() throws IOException {
        List<ChangelogRelease> releases = readResource(STABLE_AND_DEV, protonScope());

        Assert.assertFalse(marked(releases.get(0), "1.95.0-dev.10").installed);
        Assert.assertFalse(marked(releases.get(1), "1.94.0-dev.3").installed);
        Assert.assertFalse(marked(readResource(DEV_ONLY, protonScope()).get(0), "1.95.0-dev.17").installed);
    }

    @Test
    public void installedMarkNeedsTheHeadingOfThatVersion() throws IOException {
        List<ChangelogRelease> releases = readResource(DEV_ONLY, protonScope());

        Assert.assertFalse(marked(releases.get(0), "1.95.0").installed);
        Assert.assertTrue(marked(releases.get(0), "1.95.0-dev.18").installed);
    }

    @Test
    public void readingStopsOnceFiveVersionsWithChangesAreCollected() throws IOException {
        TrackedStream stream = new TrackedStream(changelog(20, 1, 20));

        List<ChangelogRelease> releases = read(stream, pepperScope());

        Assert.assertEquals(5, releases.size());
        Assert.assertEquals("1.20.0", releases.get(0).baseVersion);
        Assert.assertEquals("1.16.0", releases.get(4).baseVersion);
        Assert.assertTrue(stream.isClosed());
        Assert.assertTrue(stream.readBytes() < stream.size() / 2);
    }

    @Test
    public void readingStopsAfterFifteenVersionsWithoutEnoughChanges() throws IOException {
        TrackedStream stream = new TrackedStream(changelog(60, 1, 0));

        List<ChangelogRelease> releases = read(stream, pepperScope());

        Assert.assertTrue(releases.isEmpty());
        Assert.assertTrue(stream.isClosed());
        Assert.assertTrue(stream.readBytes() < stream.size() / 2);
    }

    @Test
    public void versionsBeyondTheFifteenthAreNotListedEvenWithChanges() throws IOException {
        TrackedStream stream = new TrackedStream(changelogWithChangesIn(30, 12, 15, 16));

        List<ChangelogRelease> releases = read(stream, pepperScope());

        Assert.assertEquals(2, releases.size());
        Assert.assertEquals("1.19.0", releases.get(0).baseVersion);
        Assert.assertEquals("1.16.0", releases.get(1).baseVersion);
    }

    @Test
    public void fewerVersionsThanTheStopRulesReadTheWholeFile() throws IOException {
        List<ChangelogRelease> releases = read(new TrackedStream(changelog(3, 1, 3)), pepperScope());

        Assert.assertEquals(3, releases.size());
    }

    @Test
    public void readBudgetCutInsideAReleaseDropsThatUnfinishedRelease() throws IOException {
        StringBuilder text = new StringBuilder(versionBlock(0, 3));
        text.append("## [1.2.0](x) (2026-01-01)\n\n### Bug Fixes\n\n").append(pepperLine(2));
        String filler = new String(new char[KIBIBYTE]).replace('\0', 'x') + "\n";
        for (int index = 0; index < 1100; index++) {
            text.append(filler);
        }
        text.append(versionBlock(0, 99));

        List<ChangelogRelease> releases = read(new TrackedStream(text.toString()), pepperScope());

        Assert.assertEquals(1, releases.size());
        Assert.assertEquals("1.3.0", releases.get(0).baseVersion);
    }

    @Test
    public void commitRepeatedInAnOlderVersionIsListedOnce() throws IOException {
        String text = block("1.2.0", "* **Pepper - Menu:** same (" + commit(1) + ")\n")
                + block("1.1.0", "* **Pepper - Menu:** same (" + commit(1) + ")\n");

        List<ChangelogRelease> releases = read(new TrackedStream(text), pepperScope());

        Assert.assertEquals(1, releases.size());
        Assert.assertEquals("1.2.0", releases.get(0).baseVersion);
    }

    @Test
    public void everyEntryKeepsItsCommit() throws IOException {
        String text = block("1.2.0", pepperLine(7) + "* **Pepper - Menu:** no link\n");

        List<ChangelogRelease> releases = read(new TrackedStream(text), pepperScope());

        Assert.assertEquals(sha(7), releases.get(0).changes.get(0).sha);
        Assert.assertNull(releases.get(0).changes.get(1).sha);
    }

    @Test
    public void entriesOfOtherAppsAndUnknownSectionsAreIgnored() throws IOException {
        String text = "## [1.2.0](x) (2026-01-02)\n\n### Bug Fixes\n\n" + "* **Other - Menu:** not ours (" + commit(1)
                + ")\n" + "* **Pepper - Menu:** ours (" + commit(2) + ")\n\n"
                + "### Reverts\n\n* **Pepper - Menu:** reverted (" + commit(3) + ")\n";

        List<ChangelogRelease> releases = read(new TrackedStream(text), pepperScope());

        Assert.assertEquals(1, releases.get(0).changes.size());
        Assert.assertEquals("Menu", releases.get(0).changes.get(0).scope);
        Assert.assertEquals("Ours", releases.get(0).changes.get(0).text);
        Assert.assertEquals(ChangeType.FIX, releases.get(0).changes.get(0).type);
    }

    @Test
    public void releaseWithAppNamesShowsEachAppOnlyItsOwnLine() throws IOException {
        for (String app : SIBLING_APPS) {
            Assert.assertEquals(Collections.singletonList(supportText(app)), supportTexts("1.114.0-dev.1", app));
        }
    }

    @Test
    public void releaseWithAppNamesShowsLinesOfSeveralAppsAndOfEveryMenu() throws IOException {
        String text = "## [1.114.0](x)\n\n### Bug Fixes\n\n* **Proton Pass, Proton Pass (F-Droid):** ours\n"
                + "* **Shared - Patches menu:** ours too\n* **Proton Pass, Proton VPN:** not ours\n";

        List<ChangelogRelease> releases = read(new TrackedStream(text), siblingScope("Proton Pass (F-Droid)"));

        Assert.assertEquals(2, releases.get(0).changes.size());
        Assert.assertEquals("Ours", releases.get(0).changes.get(0).text);
        Assert.assertEquals("Ours too", releases.get(0).changes.get(1).text);
    }

    @Test
    public void releaseWithShortNamesShowsAVariantTheLinesOfItsBaseApp() throws IOException {
        Assert.assertEquals(Arrays.asList(supportText("Proton Pass"), supportText("Proton Pass (F-Droid)")),
                supportTexts("1.113.0", "Proton Pass (F-Droid)"));
        Assert.assertEquals(Arrays.asList(supportText("Proton VPN"), supportText("Proton VPN (F-Droid)")),
                supportTexts("1.113.0", "Proton VPN (F-Droid)"));
        Assert.assertEquals(Arrays.asList(supportText("RedReader"), supportText("RedReader Alpha")),
                supportTexts("1.113.0", "RedReader Alpha"));
        Assert.assertEquals(Arrays.asList(supportText("Pepper"), supportText("Pepper NL")),
                supportTexts("1.113.0", "Pepper NL"));
    }

    @Test
    public void headingWithoutADateKeepsTheVersion() throws IOException {
        String text = "## [1.2.0](x)\n\n### Bug Fixes\n\n* **Pepper - Menu:** ours\n";

        List<ChangelogRelease> releases = read(new TrackedStream(text), pepperScope());

        Assert.assertNull(releases.get(0).date);
        Assert.assertEquals("1.2.0", releases.get(0).baseVersion);
    }

    @Test
    public void fileWithoutALeadingVersionHeadingIsRejected() throws IOException {
        Assert.assertNull(read(new TrackedStream("<html>not a changelog</html>\n"), pepperScope()));
        Assert.assertNull(read(new TrackedStream("## [Unreleased](x)\n"), pepperScope()));
    }

    @Test
    public void emptyFileIsRejected() throws IOException {
        Assert.assertNull(read(new TrackedStream(""), pepperScope()));
    }

    private static List<ChangelogRelease> read(InputStream stream, CheckScope checkScope) throws IOException {
        ReleaseHistoryCollector collector = new ReleaseHistoryCollector(checkScope);
        return ChangelogParser.parse(stream, collector) ? collector.releases() : null;
    }

    private static ChangelogRelease marked(ChangelogRelease release, String installed) {
        return release.withInstalled(BundleVersion.parse(installed));
    }

    private static List<ChangelogRelease> readResource(String name, CheckScope checkScope) throws IOException {
        InputStream stream = ReleaseHistoryCollectorTest.class.getResourceAsStream(name);
        Assert.assertNotNull(stream);
        List<ChangelogRelease> releases = read(stream, checkScope);
        Assert.assertNotNull(releases);
        return releases;
    }

    private static List<String> supportTexts(String version, String app) throws IOException {
        StringBuilder text = new StringBuilder("## [" + version + "](x)\n\n### Updated App Support\n\n");
        for (String sibling : SIBLING_APPS) {
            text.append("* **")
                .append(sibling)
                .append(":** add support for `")
                .append(siblingVersion(sibling))
                .append("`\n");
        }
        List<String> texts = new ArrayList<>();
        for (ChangeEntry change : read(new TrackedStream(text.toString()), siblingScope(app)).get(0).changes) {
            texts.add(change.text);
        }
        return texts;
    }

    private static String supportText(String app) {
        return "Add support for " + siblingVersion(app);
    }

    private static String siblingVersion(String app) {
        return "2." + Arrays.asList(SIBLING_APPS).indexOf(app);
    }

    private static CheckScope siblingScope(String app) {
        return new CheckScope("1.113.0", app, Arrays.asList(app.replace(" (F-Droid)", ""), app),
                Arrays.asList("Shared", app.split(" ")[0]), Collections.singleton("Patches menu"), true);
    }

    private static CheckScope protonScope() {
        return protonScope("Proton");
    }

    private static CheckScope protonScope(String appScope) {
        return new CheckScope("1.95.0", appScope, Collections.singletonList(appScope), Collections.<String>emptyList(),
                new HashSet<String>(), true);
    }

    private static CheckScope pepperScope() {
        return protonScope("Pepper");
    }

    private static String changelog(int versions, int firstWithChange, int lastWithChange) {
        StringBuilder text = new StringBuilder();
        for (int version = versions; version >= 1; version--) {
            boolean ours = (version >= firstWithChange && version <= lastWithChange);
            text.append(block("1." + version + ".0", (ours) ? pepperLine(version) : otherLine(version)));
        }
        return text.toString();
    }

    private static String changelogWithChangesIn(int versions, int... versionsWithChange) {
        List<Integer> ours = new ArrayList<>();
        for (int version : versionsWithChange) {
            ours.add(version);
        }
        StringBuilder text = new StringBuilder();
        for (int version = versions; version >= 1; version--) {
            int rank = versions - version + 1;
            text.append(block("1." + version + ".0", (ours.contains(rank)) ? pepperLine(version) : otherLine(version)));
        }
        return text.toString();
    }

    private static String versionBlock(int tag, int version) {
        return block("1." + version + ".0", pepperLine(version + tag));
    }

    private static String block(String version, String entries) {
        StringBuilder text = new StringBuilder("## [" + version + "](x) (2026-01-01)\n\n### Bug Fixes\n\n");
        text.append(entries);
        for (int index = 0; index < FILLER_LINES_PER_VERSION; index++) {
            text.append("* **Other - Menu:** filler line\n");
        }
        return text.append("\n").toString();
    }

    private static String pepperLine(int index) {
        return "* **Pepper - Menu:** change " + index + " (" + commit(index) + ")\n";
    }

    private static String otherLine(int index) {
        return "* **Other - Menu:** change " + index + " (" + commit(1000 + index) + ")\n";
    }

    private static String commit(int index) {
        return "[" + sha(index).substring(33) + "](" + REPOSITORY + "/commit/" + sha(index) + ")";
    }

    private static String sha(int index) {
        return String.format("%040x", index);
    }

}

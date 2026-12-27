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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

public class SettingsSearchTest {

    private static final List<SearchEntry> ENTRIES = List.of(
            new SearchEntry("Keep deleted messages", "Keeps messages the sender deleted.", "Chats"),
            new SearchEntry("Hide ads", "Hides banners in chats.", "Ads"),
            new SearchEntry("Snooze chats forever", "Keeps chats muted.", "Chats"),
            new SearchEntry("Hide Wi-Fi notice", "", "Privacy"), new SearchEntry("Café theme", "", "Appearance"),
            new SearchEntry("\u4fdd\u5b58\u804a\u5929\u8bb0\u5f55", "", "\u56de\u590d"),
            new SearchEntry("Dark mode", "Uses black surfaces.", "Appearance"));

    @Test
    public void wordStartsMatchInAnyOrder() {
        Assert.assertEquals(List.of("Keep deleted messages"), titles("mess del"));
    }

    @Test
    public void caseAndAccentsAreIgnored() {
        Assert.assertEquals(List.of("Caf\u00e9 theme"), titles("CAFE"));
    }

    @Test
    public void hyphenInsideAWordIsSkipped() {
        Assert.assertEquals(List.of("Hide Wi-Fi notice"), titles("wifi"));
    }

    @Test
    public void everyChineseCharacterStartsAWord() {
        Assert.assertEquals(List.of("\u4fdd\u5b58\u804a\u5929\u8bb0\u5f55"), titles("\u804a\u5929"));
    }

    @Test
    public void sectionNameFindsItsRows() {
        Assert.assertEquals(List.of("Caf\u00e9 theme", "Dark mode"), titles("appearance"));
    }

    @Test
    public void sectionWordNarrowsARowMatchButNeverReplacesIt() {
        Assert.assertEquals(List.of("Dark mode"), titles("appearance dark"));
        Assert.assertEquals(List.of(), titles("appearance bananas"));
    }

    @Test
    public void oneWrongLetterStillFindsTheRow() {
        Assert.assertEquals(List.of("Keep deleted messages"), titles("delated"));
        Assert.assertEquals(List.of("Keep deleted messages"), titles("deletde"));
    }

    @Test
    public void shortWordsMustBeSpelledRight() {
        Assert.assertEquals(List.of(), titles("drak"));
    }

    @Test
    public void matchInsideAWordNeedsFourLetters() {
        Assert.assertEquals(List.of("Dark mode"), titles("faces"));
        Assert.assertEquals(List.of(), titles("ark"));
    }

    @Test
    public void rangesPointIntoTheOriginalText() {
        SearchMatch match = SettingsSearch.find("wifi", ENTRIES).get(0);
        TextRange range = match.titleRanges.get(0);
        Assert.assertEquals("Wi-Fi", match.entry.title.substring(range.start, range.end));
    }

    @Test
    public void punctuationAloneSearchesNothing() {
        Assert.assertEquals(List.of(), titles(" - "));
    }

    private static List<String> titles(String query) {
        List<String> titles = new ArrayList<>();
        for (SearchMatch match : SettingsSearch.find(query, ENTRIES)) {
            titles.add(match.entry.title);
        }
        return titles;
    }

}

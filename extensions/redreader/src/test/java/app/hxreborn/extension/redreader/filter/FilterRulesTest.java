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
package app.hxreborn.extension.redreader.filter;

import java.util.EnumMap;
import java.util.Map;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class FilterRulesTest {

    private static FilterRules rules(FilterField field, String text) {
        Map<FilterField, String> map = new EnumMap<>(FilterField.class);
        map.put(field, text);
        return new FilterRules(map);
    }

    private static Map<FilterField, String> post(String title, String subreddit, String flair) {
        Map<FilterField, String> post = new EnumMap<>(FilterField.class);
        post.put(FilterField.TITLE, title);
        post.put(FilterField.SUBREDDIT, subreddit);
        post.put(FilterField.FLAIR, flair);
        return post;
    }

    private static Map<FilterField, String> post(String author, String domain) {
        Map<FilterField, String> post = new EnumMap<>(FilterField.class);
        post.put(FilterField.AUTHOR, author);
        post.put(FilterField.DOMAIN, domain);
        return post;
    }

    @Test
    public void matchTitleKeywordsIgnoringCase() {
        FilterRules rules = rules(FilterField.TITLE, "spoiler\npolitics");
        assertTrue(rules.matches(post("Contains a SPOILER", "pics", null)));
        assertTrue(rules.matches(post("Politics today", "pics", null)));
        assertFalse(rules.matches(post("A landscape", "pics", null)));
    }

    @Test
    public void matchSubredditNamesExactly() {
        FilterRules rules = rules(FilterField.SUBREDDIT, "news");
        assertTrue(rules.matches(post("Title", "NEWS", null)));
        assertFalse(rules.matches(post("Title", "worldnews", null)));
    }

    @Test
    public void matchSubredditNamesTypedWithPrefix() {
        FilterRules rules = rules(FilterField.SUBREDDIT, "r/Pics\n/r/news");
        assertTrue(rules.matches(post("Title", "pics", null)));
        assertTrue(rules.matches(post("Title", "news", null)));
        assertFalse(rules.matches(post("Title", "worldnews", null)));
    }

    @Test
    public void matchSubredditRegularExpressions() {
        FilterRules rules = rules(FilterField.SUBREDDIT, "/^(world)?news$/");
        assertTrue(rules.matches(post("Title", "WorldNews", null)));
        assertFalse(rules.matches(post("Title", "newsroom", null)));
    }

    @Test
    public void matchPostFlairWithoutMatchingTitle() {
        FilterRules rules = rules(FilterField.FLAIR, "spoiler");
        assertTrue(rules.matches(post("Title", "pics", "Possible SPOILERS")));
        assertFalse(rules.matches(post("spoiler", "pics", null)));
    }

    @Test
    public void matchAuthorNamesExactlyWithOrWithoutUserPrefix() {
        FilterRules rules = rules(FilterField.AUTHOR, "u/Spammer\n/u/other\nthird");
        assertTrue(rules.matches(post("spammer", "example.com")));
        assertTrue(rules.matches(post("OTHER", "example.com")));
        assertTrue(rules.matches(post("Third", "example.com")));
        assertFalse(rules.matches(post("spammer2", "example.com")));
        assertFalse(rules.matches(post("notspammer", "example.com")));
    }

    @Test
    public void matchAuthorRegularExpressions() {
        FilterRules rules = rules(FilterField.AUTHOR, "/bot$/");
        assertTrue(rules.matches(post("NewsBot", "example.com")));
        assertFalse(rules.matches(post("robotics", "example.com")));
    }

    @Test
    public void matchDomainAndItsSubdomains() {
        FilterRules rules = rules(FilterField.DOMAIN, "example.com");
        assertTrue(rules.matches(post("someone", "example.com")));
        assertTrue(rules.matches(post("someone", "News.Example.com")));
        assertFalse(rules.matches(post("someone", "notexample.com")));
        assertFalse(rules.matches(post("someone", "example.com.evil.org")));
        assertFalse(rules.matches(post("someone", "exampleXcom")));
    }

    @Test
    public void matchDomainRegularExpressions() {
        FilterRules rules = rules(FilterField.DOMAIN, "/^self\\./");
        assertTrue(rules.matches(post("someone", "self.pics")));
        assertFalse(rules.matches(post("someone", "i.redd.it")));
    }

    @Test
    public void treatPlainKeywordsAsLiterals() {
        FilterRules rules = rules(FilterField.TITLE, "a.b");
        assertTrue(rules.matches(post("a.b", null, null)));
        assertFalse(rules.matches(post("axb", null, null)));
    }

    @Test
    public void acceptBlankLinesAndWindowsLineEndings() {
        FilterRules rules = rules(FilterField.TITLE, "  first  \r\n\r\nsecond\r\n");
        assertTrue(rules.matches(post("second", null, null)));
        assertFalse(rules.matches(post("other", null, null)));
    }

    @Test
    public void ignoreNullAndEmptyFields() {
        Map<FilterField, String> text = new EnumMap<>(FilterField.class);
        for (FilterField field : FilterField.values()) {
            text.put(field, "keyword");
        }
        FilterRules rules = new FilterRules(text);
        assertFalse(rules.matches(post(null, null, null)));
        assertFalse(rules.matches(post("", "", "")));
        assertFalse(rules.matches(post("", "")));
    }

    @Test
    public void rejectInvalidAndEmptyExpressions() {
        assertThrows(IllegalArgumentException.class, () -> rules(FilterField.SUBREDDIT, "/[/"));
        assertThrows(IllegalArgumentException.class, () -> rules(FilterField.TITLE, "//"));
        assertThrows(IllegalArgumentException.class, () -> rules(FilterField.AUTHOR, "/(/"));
        assertThrows(IllegalArgumentException.class, () -> rules(FilterField.DOMAIN, "//"));
    }

    @Test
    public void matchUnicodeCaseVariants() {
        assertTrue(rules(FilterField.TITLE, "café").matches(post("CAFÉ", null, null)));
    }

}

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
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

public final class MessageMenuTest {

    private static final Object MESSAGE = new Object();

    private static final Object SESSION = new Object();

    @Test
    public void appendTheItemOfAnEnabledRow() {
        FakeRow row = new FakeRow(true, "item");
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, Collections.<MenuRow>singletonList(row), MESSAGE, SESSION);

        Assert.assertEquals(1, items.size());
        Assert.assertEquals("item", items.get(0));
        Assert.assertSame(MESSAGE, row.lastMessage);
        Assert.assertSame(SESSION, row.lastSession);
    }

    @Test
    public void skipADisabledRowWithoutBuildingItsItem() {
        FakeRow row = new FakeRow(false, "item");
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, Collections.<MenuRow>singletonList(row), MESSAGE, SESSION);

        Assert.assertTrue(items.isEmpty());
        Assert.assertEquals(0, row.builds);
    }

    @Test
    public void skipARowThatBuildsNoItem() {
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, Collections.<MenuRow>singletonList(new FakeRow(true, null)), MESSAGE, SESSION);

        Assert.assertTrue(items.isEmpty());
    }

    @Test
    public void appendNothingWithoutAMessage() {
        FakeRow row = new FakeRow(true, "item");
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, Collections.<MenuRow>singletonList(row), null, SESSION);

        Assert.assertTrue(items.isEmpty());
        Assert.assertEquals(0, row.builds);
    }

    @Test
    public void keepTheRowOrder() {
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, Arrays.<MenuRow>asList(new FakeRow(true, "first"),
                new FakeRow(false, "skipped"), new FakeRow(true, "second")), MESSAGE, SESSION);

        Assert.assertEquals(2, items.size());
        Assert.assertEquals("first", items.get(0));
        Assert.assertEquals("second", items.get(1));
    }

    @Test
    public void reuseTheItemForTheSameMessageAndRow() {
        FakeRow row = new FakeRow(true, null);
        row.factory = new Object();
        List<MenuRow> rows = Collections.<MenuRow>singletonList(row);
        List<Object> first = new ArrayList<>();
        List<Object> second = new ArrayList<>();

        MessageMenu.append(first, rows, MESSAGE, SESSION);
        MessageMenu.append(second, rows, MESSAGE, SESSION);

        Assert.assertEquals(1, row.builds);
        Assert.assertSame(first.get(0), second.get(0));
    }

    @Test
    public void buildAnItemPerMessage() {
        FakeRow row = new FakeRow(true, null);
        row.factory = new Object();
        List<MenuRow> rows = Collections.<MenuRow>singletonList(row);
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, rows, new Object(), SESSION);
        MessageMenu.append(items, rows, new Object(), SESSION);

        Assert.assertEquals(2, row.builds);
        Assert.assertNotSame(items.get(0), items.get(1));
    }

    @Test
    public void buildAnItemPerEqualButDistinctMessage() {
        FakeRow row = new FakeRow(true, null);
        row.factory = new Object();
        List<MenuRow> rows = Collections.<MenuRow>singletonList(row);
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, rows, new String("same"), SESSION);
        MessageMenu.append(items, rows, new String("same"), SESSION);

        Assert.assertEquals(2, row.builds);
        Assert.assertNotSame(items.get(0), items.get(1));
    }

    @Test
    public void buildAgainAfterTheRowWasDisabled() {
        FakeRow row = new FakeRow(true, null);
        row.factory = new Object();
        List<MenuRow> rows = Collections.<MenuRow>singletonList(row);
        Object message = new Object();
        List<Object> items = new ArrayList<>();

        MessageMenu.append(items, rows, message, SESSION);
        row.enabled = false;
        MessageMenu.append(items, rows, message, SESSION);
        row.enabled = true;
        MessageMenu.append(items, rows, message, SESSION);

        Assert.assertEquals(2, items.size());
        Assert.assertSame(items.get(0), items.get(1));
    }

    private static final class FakeRow implements MenuRow {

        private boolean enabled;

        private final Object item;

        private Object factory;

        private int builds;

        private Object lastMessage;

        private Object lastSession;

        FakeRow(boolean enabled, Object item) {
            this.enabled = enabled;
            this.item = item;
        }

        @Override
        public boolean enabled() {
            return this.enabled;
        }

        @Override
        public Object item(Object message, Object session) {
            this.builds++;
            this.lastMessage = message;
            this.lastSession = session;
            return (this.factory != null) ? new Object() : this.item;
        }

    }

}

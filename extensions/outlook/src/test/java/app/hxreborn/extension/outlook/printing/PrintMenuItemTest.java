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
package app.hxreborn.extension.outlook.printing;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class PrintMenuItemTest {

    private static final int FLAG = 1;

    private static final int PRINT = 2;

    private static final int DELETE = 3;

    private Menu menu;

    @Before
    public void openMenu() {
        Context context = RuntimeEnvironment.getApplication();
        this.menu = new PopupMenu(context, new View(context)).getMenu();
        this.menu.add(Menu.NONE, FLAG, Menu.NONE, "Flag");
    }

    @Test
    public void printComesFirstAndKeepsItsTitleAndIcon() {
        // given
        Drawable icon = new ColorDrawable();
        this.menu.add(Menu.NONE, PRINT, Menu.NONE, "Print").setIcon(icon);
        this.menu.add(Menu.NONE, DELETE, Menu.NONE, "Delete");

        // when
        PrintMenuItem.moveToTop(this.menu, PRINT);

        // then
        MenuItem first = this.menu.getItem(0);
        assertEquals(PRINT, first.getItemId());
        assertEquals("Print", first.getTitle());
        assertSame(icon, first.getIcon());
        assertEquals(3, this.menu.size());
    }

    @Test
    public void menuWithoutPrintStaysAsItIs() {
        PrintMenuItem.moveToTop(this.menu, PRINT);

        assertEquals(1, this.menu.size());
        assertEquals(FLAG, this.menu.getItem(0).getItemId());
    }

}

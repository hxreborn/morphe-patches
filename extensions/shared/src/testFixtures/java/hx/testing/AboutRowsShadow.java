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
package hx.testing;

import java.util.List;

import android.view.View;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.patchesmenu.MenuAboutRows;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.about.MenuAboutHost;

@Implements(MenuAboutRows.class)
@SuppressWarnings("unused")
public final class AboutRowsShadow {

    private AboutRowsShadow() {
    }

    @Implementation
    public static void add(PatchesMenuScreen menu, List<View> rows) {
        MenuAboutHost.add(menu, rows);
    }

}

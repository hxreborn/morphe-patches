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

import java.util.List;

import android.view.View;
import android.widget.ScrollView;

final class MenuContent {

    private final PatchesMenuScreen menu;

    private final MenuPages pages;

    private SectionedMenu sectionedMenu;

    private NewSettings newSettings;

    MenuContent(PatchesMenuScreen menu, MenuPages pages) {
        this.menu = menu;
        this.pages = pages;
    }

    View create(List<MenuSection> sections, Runnable reset, LargeTopAppBar appBar, ScrollView scroll) {
        if (!SectionedMenu.isUseful(sections)) {
            this.sectionedMenu = null;
            return SectionedMenu.flatColumn(this.menu, sections, reset);
        }
        if (this.newSettings == null) {
            this.newSettings = NewSettings.of(this.menu.activity());
        }
        this.sectionedMenu = new SectionedMenu(this.menu, this.pages, sections, reset, appBar, scroll,
                this.newSettings);
        return this.sectionedMenu.createView();
    }

    void rebuild(Runnable build) {
        SectionedMenu previous = this.sectionedMenu;
        if (previous == null) {
            build.run();
            return;
        }
        MenuPosition position = previous.position();
        previous.leaveAppBar();
        this.sectionedMenu = null;
        build.run();
        if (this.sectionedMenu != null) {
            this.sectionedMenu.restore(position, previous);
        } else if (position.section != null) {
            this.pages.close();
        }
    }

    boolean closeSearch() {
        return this.sectionedMenu != null && this.sectionedMenu.closeSearch();
    }

    MenuPosition position(ScrollView scroll) {
        if (this.sectionedMenu != null) {
            return this.sectionedMenu.position();
        }
        return new MenuPosition((scroll != null) ? scroll.getScrollY() : 0, null, null, 0);
    }

    void restore(MenuPosition position, ScrollView scroll) {
        if (this.sectionedMenu != null) {
            this.sectionedMenu.restore(position);
        } else if (scroll != null && position.scrollY > 0) {
            AfterLayout.run(scroll, () -> scroll.scrollTo(0, position.scrollY));
        }
    }

}

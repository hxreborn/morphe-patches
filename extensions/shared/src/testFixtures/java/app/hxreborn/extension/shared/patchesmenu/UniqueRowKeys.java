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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.view.View;
import android.widget.ScrollView;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.annotation.RealObject;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.util.ReflectionHelpers.ClassParameter;

@Implements(value = MenuContent.class, isInAndroidSdk = false)
@SuppressWarnings("unused")
public final class UniqueRowKeys {

    @RealObject
    private MenuContent menuContent;

    @Implementation
    public View create(List<MenuSection> sections, Runnable reset, LargeTopAppBar appBar, ScrollView scroll) {
        Set<String> keys = new HashSet<>();
        for (MenuSection section : sections) {
            for (int index = 0; index < section.card.getChildCount(); index++) {
                RowLabels labels = RowLabels.of(section.card.getChildAt(index));
                if (labels != null && (labels.key() == null || !keys.add(labels.key()))) {
                    throw new AssertionError("Settings row needs a key of its own: " + labels.title());
                }
            }
        }
        return Shadow.directlyOn(this.menuContent, MenuContent.class, "create",
                ClassParameter.from(List.class, sections), ClassParameter.from(Runnable.class, reset),
                ClassParameter.from(LargeTopAppBar.class, appBar), ClassParameter.from(ScrollView.class, scroll));
    }

}

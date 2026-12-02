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
package app.hxreborn.extension.showly.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import app.hxreborn.extension.showly.navigation.NavigationBarPreview;

@SuppressWarnings("unused")
public final class PatchesMenuRow extends LinearLayout {

    public PatchesMenuRow(Context context, AttributeSet attributes) {
        super(context, attributes);
        setOnClickListener((view) -> {
            NavigationBarPreview.captureSelectedTab(view);
            PatchesSettingsActivity.open(view.getContext());
        });
    }

}

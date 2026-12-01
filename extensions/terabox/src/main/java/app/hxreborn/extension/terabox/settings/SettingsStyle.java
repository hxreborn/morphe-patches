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
package app.hxreborn.extension.terabox.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.widget.CheckBox;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private final Context context;

    SettingsStyle(Context context) {
        super(context, false, context.getColor(pageBackgroundColor()), context.getColor(cardBackgroundColor()),
                context.getColor(dividerColor()), context.getColor(primaryTextColor()),
                context.getColor(secondaryTextColor()), context.getColor(primaryTextColor()),
                context.getColor(dividerColor()), Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.context = context;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

    @Override
    protected int rippleMaskColor() {
        return this.screenBackground;
    }

    static int pageBackgroundColor() {
        return 0;
    }

    static int cardBackgroundColor() {
        return 0;
    }

    static int dividerColor() {
        return 0;
    }

    static int primaryTextColor() {
        return 0;
    }

    static int secondaryTextColor() {
        return 0;
    }

    static int switchButtonDrawable() {
        return 0;
    }

    static int backIconDrawable() {
        return 0;
    }

    void styleSwitch(CheckBox control) {
        Drawable button = hostDrawable(switchButtonDrawable());
        if (button != null) {
            control.setButtonDrawable(button);
        }
    }

    private Drawable hostDrawable(int identifier) {
        Drawable drawable = this.context.getDrawable(identifier);
        return (drawable != null) ? drawable.mutate() : null;
    }

}

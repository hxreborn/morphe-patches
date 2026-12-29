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
package app.hxreborn.extension.viber.header;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ImageSpan;
import android.util.TypedValue;

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class HeaderTitle {

    private HeaderTitle() {
    }

    public static CharSequence replace(Context context, CharSequence original) {
        HeaderLogo logo = PatchSettings.headerLogo();
        if (original == null || logo == HeaderLogo.ORIGINAL) {
            return original;
        }
        return create(context, logo, original.toString(), titleColor(context));
    }

    public static CharSequence create(Context context, HeaderLogo logo, String spokenText, int color) {
        SpannableString title = new SpannableString(spokenText);
        title.setSpan(new ImageSpan(context, new HeaderImage(context, color).create(logo)), 0, title.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        return title;
    }

    private static int titleColor(Context context) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(titleColorAttribute(), value, true);
        return (value.resourceId != 0) ? context.getColor(value.resourceId) : value.data;
    }

    static int titleColorAttribute() {
        return 0;
    }

}

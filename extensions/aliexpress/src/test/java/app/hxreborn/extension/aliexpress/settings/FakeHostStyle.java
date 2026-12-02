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
package app.hxreborn.extension.aliexpress.settings;

import android.content.Context;
import android.widget.CompoundButton;
import android.widget.Switch;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(value = SettingsStyle.class, isInAndroidSdk = false)
public final class FakeHostStyle {

    @Implementation
    public static int whiteColor() {
        return android.R.color.white;
    }

    @Implementation
    public static int lightGrayColor() {
        return android.R.color.darker_gray;
    }

    @Implementation
    public static int brandColor() {
        return android.R.color.holo_red_light;
    }

    @Implementation
    public static CompoundButton createSwitch(Context context) {
        return new Switch(context);
    }

}

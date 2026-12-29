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
package app.hxreborn.extension.kick.settings;

import android.content.res.AssetManager;
import android.graphics.Typeface;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(value = SettingsStyle.class, isInAndroidSdk = false)
@SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
public final class HostStyle {

    @Implementation
    protected static Typeface regular(AssetManager assets) {
        return Typeface.DEFAULT;
    }

    @Implementation
    protected static Typeface medium(AssetManager assets) {
        return Typeface.DEFAULT_BOLD;
    }

    @Implementation
    protected int backIconResource() {
        return android.R.drawable.ic_menu_revert;
    }

}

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
package app.hxreborn.extension.deepseek.wallpaper;

import android.content.Context;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

final class VisibilitySetting implements SliderSetting {

    static final String TITLE_NAME = "hx_deepseek_wallpaper_visibility";

    static final String TITLE = "Wallpaper visibility";

    private static final String ICON = "hx_deepseek_ic_opacity";

    private static final String DESCRIPTION_NAME = "hx_deepseek_wallpaper_visibility_description";

    private static final String DESCRIPTION = "Sets how strong the picture is";

    static int progress(int visibility) {
        return Math.max(0, Math.min(ChatWallpaper.VISIBILITY_MAX, visibility)) - ChatWallpaper.VISIBILITY_MIN;
    }

    static int visibility(int progress) {
        return Math.max(0, Math.min(maxProgress(), progress)) + ChatWallpaper.VISIBILITY_MIN;
    }

    private static int maxProgress() {
        return ChatWallpaper.VISIBILITY_MAX - ChatWallpaper.VISIBILITY_MIN;
    }

    @Override
    public String key() {
        return PatchSettings.CHAT_WALLPAPER_VISIBILITY;
    }

    @Override
    public String iconName() {
        return ICON;
    }

    @Override
    public String title() {
        return TITLE;
    }

    @Override
    public String title(Context context) {
        return MenuStrings.text(context, TITLE_NAME, TITLE);
    }

    @Override
    public String description() {
        return DESCRIPTION;
    }

    @Override
    public String description(Context context) {
        return MenuStrings.text(context, DESCRIPTION_NAME, DESCRIPTION);
    }

    @Override
    public int max() {
        return maxProgress();
    }

    @Override
    public int defaultValue() {
        return progress(ChatWallpaper.VISIBILITY_DEFAULT);
    }

    @Override
    public int read(Context context) {
        return progress(ChatWallpaper.visibility());
    }

    @Override
    public void write(Context context, int value) {
        PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_VISIBILITY, visibility(value));
    }

    @Override
    public String label(int value) {
        return visibility(value) + "%";
    }

    @Override
    public String label(Context context, int value) {
        return label(value);
    }

    @Override
    public boolean isSupported() {
        return true;
    }

}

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
package app.hxreborn.extension.deepseek.avatar;

import android.app.Activity;
import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class AvatarRow {

    private static final String AVATAR_ICON = "hx_deepseek_ic_avatar";

    private static final String CHOOSE_ICON = "hx_deepseek_ic_image";

    private static final String REMOVE_ICON = "hx_deepseek_ic_image_off";

    private AvatarRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.CUSTOM_ASSISTANT_AVATAR);
        AvatarMode mode = AssistantAvatar.mode();
        menu.rows().patchStates().report(name, mode.showsAvatar());
        RestartSetting setting = menu.setting(PatchSettings.ASSISTANT_AVATAR_MODE, RestartPolicy.REQUIRED,
                AssistantAvatar::signature);
        Runnable changed = () -> {
            refresh.run();
            setting.changed();
        };
        String title = MenuStrings.patchName(activity, name);
        TextView value = menu.rows()
            .valueActionRow(card, setting.key(), AVATAR_ICON, title,
                    MenuStrings.patchDescription(activity, name,
                            AppliedPatches.description(AppliedPatches.CUSTOM_ASSISTANT_AVATAR)),
                    () -> new AvatarDialog(activity, menu.style()).show(title, changed));
        value.setText(AvatarDialog.label(activity, mode));
        menu.rows().showAsDefault(value, !mode.showsAvatar());
        menu.rows()
            .actionRow(card, PatchSettings.ASSISTANT_AVATAR_CHOOSE, CHOOSE_ICON,
                    MenuStrings.text(activity, "hx_deepseek_avatar_choose_title", "Choose avatar picture"),
                    MenuStrings.text(activity, "hx_deepseek_avatar_choose_summary", "Pick an image to crop"),
                    () -> AvatarPicker.pick(activity));
        if (AvatarImage.hasSavedPicture()) {
            menu.rows()
                .actionRow(card, PatchSettings.ASSISTANT_AVATAR_REMOVE, REMOVE_ICON,
                        MenuStrings.text(activity, "hx_deepseek_avatar_remove_title", "Remove avatar picture"),
                        MenuStrings.text(activity, "hx_deepseek_avatar_remove_summary", "Delete the saved picture"),
                        () -> removePicture(activity, changed));
        }
    }

    public static void deleteSavedPicture(Context context) {
        AvatarImage.Removal removal = AvatarImage.reset(context);
        AssistantAvatar.forgetModel();
        if (context instanceof Activity) {
            reportFailure((Activity) context, removal);
        }
    }

    private static void showSaveFailed(Activity activity) {
        showText(activity, "hx_menu_save_failed", "Couldn't save settings. Try again");
    }

    private static void reportFailure(Activity activity, AvatarImage.Removal removal) {
        if (removal == AvatarImage.Removal.SETTINGS_FAILED) {
            showSaveFailed(activity);
        } else if (removal == AvatarImage.Removal.FILES_REMAIN) {
            showText(activity, "hx_deepseek_avatar_delete_failed", "Couldn't delete the old picture");
        }
    }

    private static void showText(Activity activity, String name, String english) {
        Toast.makeText(activity, MenuStrings.text(activity, name, english), Toast.LENGTH_SHORT).show();
    }

    private static void removePicture(Activity activity, Runnable changed) {
        AvatarImage.Removal removal = AvatarImage.removePicture(activity);
        AssistantAvatar.forgetModel();
        if (removal != AvatarImage.Removal.SETTINGS_FAILED) {
            changed.run();
        }
        reportFailure(activity, removal);
    }

}

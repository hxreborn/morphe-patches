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
package app.hxreborn.extension.deepseek.wallpaper;

import java.io.File;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.deepseek.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

@SuppressWarnings("unused")
public final class WallpaperRows {

    private static final String PICTURE_ICON = "hx_deepseek_ic_wallpaper";

    private static final String FIT_ICON = "hx_deepseek_ic_fit";

    private static final String IMAGE_TYPE = "image/*";

    private static final String FIT_TITLE_NAME = "hx_deepseek_wallpaper_fit";

    private static final String FIT_TITLE = "Wallpaper fit";

    private static final String FIT_DESCRIPTION_NAME = "hx_deepseek_wallpaper_fit_description";

    private static final String FIT_DESCRIPTION = "Chooses where the picture sits";

    private static final String CHOOSE_NAME = "hx_deepseek_wallpaper_choose";

    private static final String CHOOSE = "Choose a picture";

    private static final String REMOVE_NAME = "hx_deepseek_wallpaper_remove";

    private static final String REMOVE = "Remove picture";

    private static final String PICTURE_SET_NAME = "hx_deepseek_wallpaper_set";

    private static final String PICTURE_SET = "Picture set";

    private static final String PICTURE_NONE_NAME = "hx_deepseek_wallpaper_none";

    private static final String PICTURE_NONE = "None";

    private static final String FAILED_NAME = "hx_deepseek_wallpaper_failed";

    private static final String FAILED = "Couldn't use that picture";

    private static final String THREAD_NAME = "hxWallpaperImport";

    private WallpaperRows() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu, Runnable refresh) {
        Activity activity = menu.activity();
        String name = AppliedPatches.name(AppliedPatches.CHAT_WALLPAPER);
        boolean hasPicture = hasPicture(activity);
        menu.rows().patchStates().report(name, hasPicture);
        RestartSetting picture = menu.setting(PatchSettings.CHAT_WALLPAPER_PICTURE, RestartPolicy.REQUIRED,
                WallpaperRows::savedPicture);
        String title = MenuStrings.patchName(activity, name);
        TextView value = menu.rows()
            .valueActionRow(card, picture.key(), PICTURE_ICON, title,
                    MenuStrings.patchDescription(activity, name,
                            AppliedPatches.description(AppliedPatches.CHAT_WALLPAPER)),
                    () -> openPicture(menu, picture, title, hasPicture, refresh));
        value.setText(text(activity, hasPicture ? PICTURE_SET_NAME : PICTURE_NONE_NAME,
                hasPicture ? PICTURE_SET : PICTURE_NONE));
        menu.rows().showAsDefault(value, !hasPicture);
        RestartSetting visibility = menu.setting(PatchSettings.CHAT_WALLPAPER_VISIBILITY, RestartPolicy.REQUIRED,
                ChatWallpaper::visibility);
        WallpaperPreview preview = hasPicture
                ? new WallpaperPreview(activity, menu.style(), WallpaperFit.fromIndex(savedFit())) : null;
        View visibilityRow = menu.rows()
            .sliderRow(card, new VisibilitySetting(), visibility, (preview != null) ? preview::invalidate : () -> {
            });
        menu.rows().requires(visibilityRow, title, hasPicture);
        if (preview != null) {
            preview.addTo(card, menu.rows());
        }
        RestartSetting fit = menu.setting(PatchSettings.CHAT_WALLPAPER_FIT, RestartPolicy.REQUIRED,
                WallpaperRows::savedFit);
        TextView fitValue = menu.rows()
            .choiceRow(card, FIT_ICON, text(activity, FIT_TITLE_NAME, FIT_TITLE),
                    text(activity, FIT_DESCRIPTION_NAME, FIT_DESCRIPTION), fitLabel(activity, savedFit()), fit,
                    (setting) -> chooseFit(menu, setting, refresh));
        menu.rows().showAsDefault(fitValue, savedFit() == WallpaperFit.FILL.ordinal());
        menu.rows().requires(SettingsRows.lastRow(card), title, hasPicture);
    }

    private static String savedPicture() {
        return PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE);
    }

    private static boolean hasPicture(Context context) {
        return !PatchSettings.text(PatchSettings.CHAT_WALLPAPER_PICTURE).isEmpty() && WallpaperStore.exists(context);
    }

    private static int savedFit() {
        return WallpaperFit.fromIndex(PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_FIT, 0)).ordinal();
    }

    private static String text(Context context, String name, String english) {
        return MenuStrings.text(context, name, english);
    }

    private static String fitLabel(Context context, int index) {
        WallpaperFit fit = WallpaperFit.fromIndex(index);
        return text(context, fit.stringName(), fit.english());
    }

    private static void openPicture(PatchesMenuScreen menu, RestartSetting picture, String title, boolean hasPicture,
            Runnable refresh) {
        Activity activity = menu.activity();
        if (!hasPicture) {
            choosePicture(activity);
            return;
        }
        String[] actions = { text(activity, CHOOSE_NAME, CHOOSE), text(activity, REMOVE_NAME, REMOVE) };
        AlertDialog dialog = new AlertDialog.Builder(activity, menu.style().dialogTheme()).setTitle(title)
            .setItems(actions, (shown, which) -> {
                if (which == 0) {
                    choosePicture(activity);
                } else {
                    removePicture(activity, picture, refresh);
                }
            })
            .setNegativeButton(text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, menu.style());
    }

    private static void choosePicture(Activity opened) {
        DocumentRequest.open(opened, IMAGE_TYPE, (current, source) -> {
            if (source == null) {
                showFailure(current);
                return;
            }
            importPicture(current, source);
        });
    }

    private static void importPicture(Activity current, Uri source) {
        Context application = current.getApplicationContext();
        int ticket = WallpaperStore.importTicket();
        PatchesSettingsActivity.discardImport(PatchSettings.CHAT_WALLPAPER_PICTURE);
        new Thread(() -> {
            File staged = WallpaperStore.stage(application, source, ticket);
            current.runOnUiThread(() -> finishImport(application, ticket, staged));
        }, THREAD_NAME).start();
    }

    private static void finishImport(Context application, int ticket, File staged) {
        String stamp = String.valueOf(System.currentTimeMillis());
        boolean saved = WallpaperStore.publish(application, staged, ticket, stamp);
        if (!saved && !WallpaperStore.isCurrent(ticket)) {
            return;
        }
        if (saved) {
            PatchesSettingsActivity.deliverImport(PatchSettings.CHAT_WALLPAPER_PICTURE, WallpaperRows::savedPicture,
                    null);
        } else {
            PatchesSettingsActivity.deliverImport(PatchSettings.CHAT_WALLPAPER_PICTURE, null,
                    text(application, FAILED_NAME, FAILED));
        }
    }

    private static void showFailure(Activity activity) {
        Toast.makeText(activity, text(activity, FAILED_NAME, FAILED), Toast.LENGTH_SHORT).show();
    }

    public static void removeSavedPicture(Activity activity) {
        if (!WallpaperStore.remove(activity)) {
            showFailure(activity);
        }
    }

    private static void removePicture(Activity activity, RestartSetting picture, Runnable refresh) {
        if (!WallpaperStore.remove(activity)) {
            showFailure(activity);
            return;
        }
        picture.changed();
        refresh.run();
    }

    static boolean saveFit(int fit) {
        int previous = PatchSettings.integer(PatchSettings.CHAT_WALLPAPER_FIT, 0);
        if (PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_FIT, fit)) {
            return true;
        }
        PatchSettings.setInteger(PatchSettings.CHAT_WALLPAPER_FIT, previous);
        return false;
    }

    private static void chooseFit(PatchesMenuScreen menu, RestartSetting setting, Runnable refresh) {
        Activity activity = menu.activity();
        WallpaperFit[] fits = WallpaperFit.values();
        String[] labels = new String[fits.length];
        for (int index = 0; index < fits.length; index++) {
            labels[index] = fitLabel(activity, index);
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, menu.style().dialogTheme())
            .setTitle(text(activity, FIT_TITLE_NAME, FIT_TITLE))
            .setSingleChoiceItems(labels, savedFit(), (shown, which) -> {
                if (saveFit(which)) {
                    setting.changed();
                } else {
                    showFailure(activity);
                }
                shown.dismiss();
                refresh.run();
            })
            .setNegativeButton(text(activity, "hx_menu_cancel", "Cancel"), null)
            .show();
        MaterialDialogStyle.apply(dialog, menu.style());
    }

}

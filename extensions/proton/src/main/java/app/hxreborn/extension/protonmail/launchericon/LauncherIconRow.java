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
package app.hxreborn.extension.protonmail.launchericon;

import java.util.List;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.protonmail.settings.MailSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class LauncherIconRow {

    private static final int PREVIEW_DP = 28;

    private static final String DESCRIPTION = "Changes the icon in the app drawer";

    private static final String DISCREET_ICON_DESCRIPTION = "Unavailable while the discreet app icon is on";

    private LauncherIconRow() {
    }

    public static void add(PatchesSettingsActivity activity, List<View> rows) {
        LauncherIcon current = LauncherIcons.current(activity);
        activity.reportPatchState(MailSettings.chooseLauncherIconName(),
                current != null && current != LauncherIcon.DEFAULT);
        rows.add(LauncherIcons.isDiscreetIconOn(activity) ? unavailableRow(activity) : choiceRow(activity, current));
    }

    private static View choiceRow(PatchesSettingsActivity activity, LauncherIcon current) {
        RestartSetting setting = activity.setting(LauncherIcons.SETTING_KEY, RestartPolicy.LIVE,
                () -> LauncherIcons.current(activity));
        LinearLayout card = activity.rows().card();
        activity.rows()
            .valueActionRow(card, LauncherIcons.SETTING_KEY, PatchesIcons.APPS, MailSettings.chooseLauncherIconName(),
                    DESCRIPTION, preview(activity, current, PREVIEW_DP), () -> new LauncherIconDialog(activity, () -> {
                        activity.recreateContent();
                        setting.changed();
                    }).show())
            .setText((current != null) ? current.label : "");
        return detach(card);
    }

    private static View unavailableRow(PatchesSettingsActivity activity) {
        LinearLayout card = activity.rows().card();
        activity.rows()
            .valueActionRow(card, LauncherIcons.SETTING_KEY, PatchesIcons.APPS, MailSettings.chooseLauncherIconName(),
                    DISCREET_ICON_DESCRIPTION, () -> {
                    });
        View row = detach(card);
        row.setAlpha(PatchesSettingsActivity.DISABLED_ROW_ALPHA);
        row.setEnabled(false);
        return row;
    }

    static ImageView preview(PatchesSettingsActivity activity, LauncherIcon icon, int sizeDp) {
        Drawable drawable = (icon != null) ? LauncherIcons.preview(activity, icon) : null;
        if (drawable == null) {
            return null;
        }
        ImageView preview = new ImageView(activity);
        preview.setImageDrawable(drawable);
        preview.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        preview.setLayoutParams(new LinearLayout.LayoutParams(activity.dp(sizeDp), activity.dp(sizeDp)));
        return preview;
    }

    private static View detach(LinearLayout card) {
        View row = card.getChildAt(0);
        card.removeView(row);
        return row;
    }

}

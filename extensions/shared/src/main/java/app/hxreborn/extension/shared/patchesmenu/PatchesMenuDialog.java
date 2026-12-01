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
package app.hxreborn.extension.shared.patchesmenu;

import android.app.Activity;
import android.app.Dialog;

public final class PatchesMenuDialog extends Dialog {

    private final Activity activity;

    private RestartReminder reminder;

    private MenuPages pages;

    public PatchesMenuDialog(Activity activity, int theme) {
        super(activity, theme);
        this.activity = activity;
    }

    void attach(RestartReminder reminder, MenuPages pages) {
        this.reminder = reminder;
        this.pages = pages;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (this.pages != null && this.pages.close()) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    public void dismiss() {
        if (this.activity.isFinishing() || this.activity.isDestroyed() || this.reminder == null
                || this.reminder.bypassLeave()) {
            super.dismiss();
            return;
        }
        this.reminder.leave(() -> super.dismiss());
    }

}

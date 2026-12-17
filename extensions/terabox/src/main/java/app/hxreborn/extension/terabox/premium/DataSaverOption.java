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
package app.hxreborn.extension.terabox.premium;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import app.hxreborn.extension.terabox.PatchSettings;

@SuppressWarnings("unused")
public final class DataSaverOption extends View {

    public DataSaverOption(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    static int dataSaverRowId() {
        return 0;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!PatchSettings.isPremiumUnlocked() || !(getParent() instanceof View)) {
            return;
        }
        View row = ((View) getParent()).findViewById(dataSaverRowId());
        if (row != null) {
            ViewGroup.LayoutParams parameters = row.getLayoutParams();
            parameters.height = 0;
            row.setLayoutParams(parameters);
        }
    }

}

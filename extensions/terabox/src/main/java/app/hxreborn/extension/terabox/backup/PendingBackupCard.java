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
package app.hxreborn.extension.terabox.backup;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import app.hxreborn.extension.terabox.PatchSettings;

@SuppressWarnings("unused")
public final class PendingBackupCard extends View {

    public PendingBackupCard(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (PatchSettings.isPendingBackupCardHidden() && getParent() instanceof View card) {
            collapse(card);
        }
    }

    private static void collapse(View card) {
        card.setPadding(0, 0, 0, 0);
        ViewGroup.LayoutParams parameters = card.getLayoutParams();
        parameters.height = 0;
        if (parameters instanceof ViewGroup.MarginLayoutParams margins) {
            margins.topMargin = 0;
            margins.bottomMargin = 0;
        }
        card.setLayoutParams(parameters);
    }

}

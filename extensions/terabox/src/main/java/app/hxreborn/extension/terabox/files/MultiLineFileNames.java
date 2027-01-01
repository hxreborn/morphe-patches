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
package app.hxreborn.extension.terabox.files;

import android.view.ViewGroup;
import android.widget.TextView;

import app.hxreborn.extension.terabox.PatchSettings;

@SuppressWarnings("unused")
public final class MultiLineFileNames {

    private MultiLineFileNames() {
    }

    static int[] stockRowLayouts() {
        return new int[0];
    }

    static int[] multiLineRowLayouts() {
        return new int[0];
    }

    public static int rowLayout(int layout) {
        if (!PatchSettings.isFileNamesMultiLine()) {
            return layout;
        }
        int[] stockLayouts = stockRowLayouts();
        for (int index = 0; index < stockLayouts.length; index++) {
            if (stockLayouts[index] == layout) {
                return multiLineRowLayouts()[index];
            }
        }
        return layout;
    }

    public static int rowHeight(int stockHeight) {
        return PatchSettings.isFileNamesMultiLine() ? ViewGroup.LayoutParams.WRAP_CONTENT : stockHeight;
    }

    public static void limitToSingleLine(TextView fileName) {
        if (!PatchSettings.isFileNamesMultiLine()) {
            fileName.setSingleLine(true);
        }
    }

}

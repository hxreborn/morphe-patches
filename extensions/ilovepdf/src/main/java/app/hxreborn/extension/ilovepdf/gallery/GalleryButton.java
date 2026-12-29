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
package app.hxreborn.extension.ilovepdf.gallery;

import java.util.List;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;

@SuppressWarnings("unused")
public final class GalleryButton {

    static final String LOG_TAG = "hxILovePdf";

    private static final String PATHS_EXTRA = "PATH_LIST_EXTRA";

    private GalleryButton() {
    }

    public static void addToTool(Activity activity, Menu menu, List<String> extensions, Object selection) {
        GallerySession session = GallerySession.ofTool(activity);
        add(activity, menu, session, PictureRequest.several(extensions), (current, paths) -> {
            for (String path : paths) {
                select(selection, path);
            }
        });
    }

    public static void addToImageChooser(Activity activity, Menu menu, List<String> extensions) {
        add(activity, menu, GallerySession.ofImageChooser(activity), PictureRequest.single(extensions),
                (current, paths) -> {
                    current.setResult(Activity.RESULT_OK, new Intent().putStringArrayListExtra(PATHS_EXTRA, paths));
                    current.finish();
                });
    }

    private static void add(Activity activity, Menu menu, GallerySession session, PictureRequest request,
            PictureReceiver receiver) {
        if (request.isEmpty()) {
            return;
        }
        Drawable icon = activity.getDrawable(iconId()).mutate();
        icon.setTint(activity.getColor(iconColorId()));
        session.deliverTo(receiver);
        MenuItem gallery = menu.add(titleId()).setIcon(icon);
        gallery.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        gallery.setOnMenuItemClickListener((item) -> {
            session.pick(request);
            return true;
        });
    }

    static int errorId() {
        return 0;
    }

    private static int titleId() {
        return 0;
    }

    private static int iconId() {
        return 0;
    }

    private static int iconColorId() {
        return 0;
    }

    private static void select(Object selection, String path) {
    }

}

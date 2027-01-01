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
package hx.subtitles;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import android.content.Context;
import android.util.Log;
import android.view.ViewTreeObserver;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class SubtitleFiles {

    private SubtitleFiles() {
    }

    public static void installIfEnabled(Context context) {
        SubtitleFileConfig config;
        try (InputStream asset = context.getAssets().open(SubtitleFileConfig.ASSET)) {
            config = SubtitleFileConfig.parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + SubtitleFileConfig.ASSET, ex);
            return;
        }
        if (!PatchSwitches.isEnabled(context, PatchSwitches.OPEN_SUBTITLE_FILES)) {
            Log.i(Logs.TAG, "subtitle files switched off");
            return;
        }
        PanelWatcher.register(context, config.panelId, (activity, panel) -> {
            SubtitleFileEntry entry = new SubtitleFileEntry(activity, panel, config);
            ViewTreeObserver observer = panel.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(entry::place);
            observer.addOnScrollChangedListener(entry::place);
            entry.place();
        });
        Log.i(Logs.TAG, "subtitle files activity callbacks registered");
    }

}

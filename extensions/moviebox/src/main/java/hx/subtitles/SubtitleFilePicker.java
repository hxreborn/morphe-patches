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

import java.io.File;
import java.io.IOException;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import hx.platform.Notices;
import hx.util.Logs;

@SuppressWarnings("deprecation")
public final class SubtitleFilePicker extends Fragment {

    private static final String TAG = "hx_subtitle_file_picker";

    private static final int REQUEST_CODE = 1;

    private static final String UNREADABLE = "Can't read this file";

    private static final String NO_CUES = "No subtitles in this file, pick an .srt";

    private static final String NO_PICKER = "No file picker on this phone";

    static void open(Activity activity, PlayedVideo video) {
        SubtitleFilePicker picker = new SubtitleFilePicker();
        picker.setArguments(video.save());
        activity.getFragmentManager().beginTransaction().add(picker, TAG).commitAllowingStateLoss();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        try {
            startActivityForResult(intent, REQUEST_CODE);
        } catch (ActivityNotFoundException ex) {
            Log.w(Logs.TAG, "no document picker", ex);
            Notices.show(NO_PICKER);
            close();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Uri uri = (resultCode == Activity.RESULT_OK && data != null) ? data.getData() : null;
        if (uri != null) {
            Context context = getActivity().getApplicationContext();
            PlayedVideo video = PlayedVideo.restore(getArguments());
            new Thread(() -> load(context, uri, video), "hx-subtitle-file").start();
        }
        close();
    }

    private void close() {
        getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
    }

    private static void load(Context context, Uri uri, PlayedVideo video) {
        try {
            SubtitleFile subtitle = SubtitleFile.read(context, uri);
            if (!subtitle.hasCues()) {
                Notices.show(NO_CUES);
                return;
            }
            String id = subtitle.idFor(video.resourceId);
            File saved = subtitle.save(context.getFilesDir(), id);
            new HostSubtitles(context.getClassLoader()).add(video, subtitle, id, saved);
        } catch (IOException | ReflectiveOperationException | RuntimeException ex) {
            Log.e(Logs.TAG, "subtitle file not loaded", ex);
            Notices.show(UNREADABLE);
        }
    }

}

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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

@SuppressWarnings("deprecation")
@TargetApi(Build.VERSION_CODES.O)
public final class GallerySession extends Fragment {

    private static final String FRAGMENT_TAG = "hx_gallery_session";

    private static final int PICK_REQUEST = 0x4859;

    private static final String WORKER_NAME = "hxILovePdfGallery";

    private static final Executor WORKER = Executors.newSingleThreadExecutor((task) -> new Thread(task, WORKER_NAME));

    private static final String OWNS_CACHE = "owns_cache";

    private static int openTools;

    private final Handler main = new Handler(Looper.getMainLooper());

    private final ArrayList<String> undelivered = new ArrayList<>();

    private Context application;

    private boolean ownsCache;

    private boolean picking;

    private PictureReceiver receiver;

    static GallerySession ofTool(Activity activity) {
        return findOrAdd(activity, true);
    }

    static GallerySession ofImageChooser(Activity activity) {
        return findOrAdd(activity, false);
    }

    private static GallerySession findOrAdd(Activity activity, boolean ownsCache) {
        FragmentManager fragments = activity.getFragmentManager();
        GallerySession session = (GallerySession) fragments.findFragmentByTag(FRAGMENT_TAG);
        if (session == null) {
            Bundle arguments = new Bundle();
            arguments.putBoolean(OWNS_CACHE, ownsCache);
            session = new GallerySession();
            session.setArguments(arguments);
            fragments.beginTransaction().add(session, FRAGMENT_TAG).commitNowAllowingStateLoss();
        }
        return session;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(true);
        this.application = getActivity().getApplicationContext();
        this.ownsCache = getArguments().getBoolean(OWNS_CACHE);
        if (this.ownsCache) {
            if (savedInstanceState == null) {
                clearUnusedPictures();
            }
            openTools++;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (this.ownsCache) {
            openTools--;
            clearUnusedPictures();
        }
    }

    void deliverTo(PictureReceiver receiver) {
        this.receiver = receiver;
        if (!this.undelivered.isEmpty()) {
            this.main.post(this::deliver);
        }
    }

    void pick(PictureRequest request) {
        if (this.picking) {
            return;
        }
        this.picking = true;
        if (PictureRequest.hasPhotoPicker()) {
            try {
                startActivityForResult(request.photoPicker(), PICK_REQUEST);
                return;
            } catch (ActivityNotFoundException ex) {
                Log.w(GalleryButton.LOG_TAG, "No photo picker, opening the document picker", ex);
            }
        }
        try {
            startActivityForResult(request.documentPicker(), PICK_REQUEST);
        } catch (ActivityNotFoundException ex) {
            Log.e(GalleryButton.LOG_TAG, "Cannot open a picture picker", ex);
            this.picking = false;
            showError();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != PICK_REQUEST) {
            return;
        }
        this.picking = false;
        if (resultCode == Activity.RESULT_OK && data != null) {
            List<Uri> pictures = PictureRequest.picked(data);
            WORKER.execute(() -> copy(pictures));
        }
    }

    private void copy(List<Uri> pictures) {
        PictureCache cache = new PictureCache(this.application);
        ArrayList<String> paths = new ArrayList<>();
        for (Uri picture : pictures) {
            try {
                paths.add(cache.copy(picture).getPath());
            } catch (IOException | RuntimeException ex) {
                Log.e(GalleryButton.LOG_TAG, "Cannot copy a picked picture", ex);
            }
        }
        this.main.post(() -> {
            if (paths.size() < pictures.size()) {
                showError();
            }
            this.undelivered.addAll(paths);
            deliver();
        });
    }

    private void deliver() {
        if (!isAdded()) {
            clearUnusedPictures();
            return;
        }
        if (this.receiver != null && !this.undelivered.isEmpty()) {
            ArrayList<String> paths = new ArrayList<>(this.undelivered);
            this.undelivered.clear();
            this.receiver.receive(getActivity(), paths);
        }
    }

    private void showError() {
        Toast.makeText(this.application, GalleryButton.errorId(), Toast.LENGTH_LONG).show();
    }

    private void clearUnusedPictures() {
        if (openTools == 0 && !isConverting()) {
            PictureCache cache = new PictureCache(this.application);
            WORKER.execute(cache::clear);
        }
    }

    private boolean isConverting() {
        ActivityManager manager = this.application.getSystemService(ActivityManager.class);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (service.foreground) {
                return true;
            }
        }
        return false;
    }

}

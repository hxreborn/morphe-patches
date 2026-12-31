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

import java.lang.reflect.Field;

import android.os.Bundle;
import android.view.View;
import android.view.ViewParent;
import hx.util.Reflect;

final class PlayedVideo {

    private static final String DIALOG = "com.transsion.subtitle.dialog.SubtitleMainDialog2";

    private static final String VIDEO = "com.transsion.baselib.db.download.DownloadBean";

    private static final String RESOURCE = "resource";

    private static final String SUBJECT = "subject";

    private static final String SUBJECT_NAME = "subject_name";

    private static final String SEASON = "season";

    private static final String EPISODE = "episode";

    final String resourceId;

    final String subjectId;

    final String subjectName;

    final int season;

    final int episode;

    private PlayedVideo(String resourceId, String subjectId, String subjectName, int season, int episode) {
        this.resourceId = resourceId;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.season = season;
        this.episode = episode;
    }

    static PlayedVideo ofPanel(View panel, int fragmentTagId) throws ReflectiveOperationException {
        for (ViewParent parent = panel.getParent(); parent instanceof View; parent = parent.getParent()) {
            Object fragment = ((View) parent).getTag(fragmentTagId);
            if (fragment != null && DIALOG.equals(fragment.getClass().getName())) {
                return of(videoOf(fragment));
            }
        }
        throw new ReflectiveOperationException("the subtitle panel has no " + DIALOG);
    }

    private static Object videoOf(Object dialog) throws ReflectiveOperationException {
        for (Field field : dialog.getClass().getDeclaredFields()) {
            if (VIDEO.equals(field.getType().getName())) {
                field.setAccessible(true);
                return field.get(dialog);
            }
        }
        throw new NoSuchFieldException(DIALOG + " has no " + VIDEO);
    }

    static PlayedVideo of(Object video) throws ReflectiveOperationException {
        if (video == null) {
            throw new ReflectiveOperationException("the subtitle panel has no video");
        }
        String resourceId = text(video, "getSubtitleResId");
        if (resourceId == null || resourceId.isEmpty()) {
            throw new ReflectiveOperationException("the video has no subtitle id");
        }
        return new PlayedVideo(resourceId, text(video, "getSubjectId"), text(video, "getSubjectName"),
                (Integer) Reflect.call(video, "getSe"), (Integer) Reflect.call(video, "getEp"));
    }

    static PlayedVideo restore(Bundle saved) {
        return new PlayedVideo(saved.getString(RESOURCE), saved.getString(SUBJECT), saved.getString(SUBJECT_NAME),
                saved.getInt(SEASON), saved.getInt(EPISODE));
    }

    Bundle save() {
        Bundle saved = new Bundle();
        saved.putString(RESOURCE, this.resourceId);
        saved.putString(SUBJECT, this.subjectId);
        saved.putString(SUBJECT_NAME, this.subjectName);
        saved.putInt(SEASON, this.season);
        saved.putInt(EPISODE, this.episode);
        return saved;
    }

    private static String text(Object video, String getter) throws ReflectiveOperationException {
        return Reflect.as(Reflect.call(video, getter), String.class);
    }

}

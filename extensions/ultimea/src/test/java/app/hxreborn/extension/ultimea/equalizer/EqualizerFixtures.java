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
package app.hxreborn.extension.ultimea.equalizer;

import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;

public final class EqualizerFixtures {

    public static final int CUSTOM_MODE = EqualizerCurve.CUSTOM_MODE;

    private EqualizerFixtures() {
    }

    public static EqualizerCurve curve(int mode, int[] gains) {
        return new EqualizerCurve(mode, gains);
    }

    public static EqualizerCurve curve(SoundState state) {
        return state.curve;
    }

    public static EqualizerCurve curve(EqualizerPreset preset) {
        return preset.curve;
    }

    public static EqualizerCurve withGain(EqualizerCurve curve, int band, int gain) {
        return curve.withGain(band, gain);
    }

    public static EqualizerCurve asCustom(EqualizerCurve curve) {
        return curve.asCustom();
    }

    public static int mode(EqualizerCurve curve) {
        return curve.mode();
    }

    public static SoundState state(EqualizerCurve curve, int xupmix) {
        return new SoundState(curve, xupmix);
    }

    public static SoundState state(EqualizerPreset preset) {
        return preset.state;
    }

    public static SoundState base(EqualizerPreset preset) {
        return preset.base;
    }

    public static SoundState withCurve(SoundState state, EqualizerCurve curve) {
        return state.withCurve(curve);
    }

    public static SoundState withXupmix(SoundState state, int xupmix) {
        return state.withXupmix(xupmix);
    }

    public static int xupmix(SoundState state) {
        return state.xupmix;
    }

    public static String baseName(EqualizerPreset preset) {
        return preset.baseName;
    }

    public static String baseName(EqualizerPresetFile file) {
        return file.baseName;
    }

    public static EqualizerPreset preset(String name, EqualizerCurve curve) {
        return EqualizerPreset.create(name, curve);
    }

    public static EqualizerPreset preset(String name, SoundState state, String baseName, SoundState base) {
        return EqualizerPreset.create(name, state, baseName, base);
    }

    public static JSONObject legacyJson(String name, EqualizerCurve curve) throws JSONException {
        return EqualizerPresetFile.json(name, curve);
    }

    public static String current(EqualizerPresetStore store) {
        return store.current();
    }

    public static void setCurrent(EqualizerPresetStore store, String id) throws JSONException, IOException {
        store.setCurrent(id);
    }

    public static EqualizerPreset createCustom(EqualizerPresetStore store, String baseName, SoundState base,
            SoundState state) throws JSONException, IOException {
        return store.createCustom(baseName, base, state);
    }

}

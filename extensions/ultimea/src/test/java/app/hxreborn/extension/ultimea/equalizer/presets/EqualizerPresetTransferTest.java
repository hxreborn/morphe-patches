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
package app.hxreborn.extension.ultimea.equalizer.presets;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.app.Application;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.ultimea.equalizer.EqualizerBasesShadow;
import app.hxreborn.extension.ultimea.equalizer.EqualizerCurve;
import app.hxreborn.extension.ultimea.equalizer.EqualizerFixtures;
import app.hxreborn.extension.ultimea.equalizer.EqualizerPreset;
import app.hxreborn.extension.ultimea.equalizer.EqualizerPresetFile;
import app.hxreborn.extension.ultimea.equalizer.EqualizerPresetStore;
import app.hxreborn.extension.ultimea.equalizer.SoundState;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 23, shadows = EqualizerBasesShadow.class)
public class EqualizerPresetTransferTest {

    private final Application application = RuntimeEnvironment.getApplication();

    private final EqualizerPresetStore store = new EqualizerPresetStore(this.application);

    private final EqualizerPresetTransfer transfer = new EqualizerPresetTransfer(this.application);

    @After
    public void clearPresets() {
        this.application.getSharedPreferences("hx_ultimea_equalizer_presets", 0).edit().clear().commit();
    }

    @Test
    public void importsCompleteCollectionWithoutChangingCurrentSelection() throws Exception {
        SoundState base = movie();
        EqualizerPreset original = EqualizerFixtures.createCustom(this.store, "Movie", base, base);
        SoundState custom = EqualizerFixtures.withXupmix(
                EqualizerFixtures.withCurve(base,
                        EqualizerFixtures.asCustom(EqualizerFixtures.withGain(EqualizerFixtures.curve(base), 4, 14))),
                0);
        EqualizerPreset first = EqualizerFixtures.preset(original.name, custom, "Movie", base);
        EqualizerPreset second = EqualizerFixtures.preset("Second", base, "Movie", base);
        List<EqualizerPreset> imported = this.transfer
            .importDocument(EqualizerPresetBundleFile.json(Arrays.asList(first, second)).toString());
        Assert.assertEquals(2, imported.size());
        Assert.assertEquals("Untitled (2)", imported.get(0).name);
        Assert.assertEquals(custom, EqualizerFixtures.state(imported.get(0)));
        Assert.assertEquals(base, EqualizerFixtures.base(imported.get(0)));
        Assert.assertEquals("Movie", EqualizerFixtures.baseName(imported.get(0)));
        Assert.assertEquals(base, EqualizerFixtures.state(imported.get(1)));
        Assert.assertEquals(original.id, EqualizerFixtures.current(this.store));
        Assert.assertEquals(3, this.store.load().size());
        Assert.assertNotEquals(first.id, imported.get(0).id);
    }

    @Test
    public void normalizesMismatchedNativeStateAndBaseBeforeSaving() throws Exception {
        SoundState mismatched = EqualizerFixtures.state(EqualizerFixtures.curve(1, new int[10]), 1);
        EqualizerPreset preset = EqualizerFixtures.preset("Changed Movie", mismatched, "Movie", mismatched);
        EqualizerPreset imported = this.transfer.importDocument(EqualizerPresetFile.json(preset).toString()).get(0);
        Assert.assertEquals(EqualizerFixtures.CUSTOM_MODE,
                EqualizerFixtures.mode(EqualizerFixtures.curve(EqualizerFixtures.state(imported))));
        Assert.assertEquals(EqualizerFixtures.CUSTOM_MODE,
                EqualizerFixtures.mode(EqualizerFixtures.curve(EqualizerFixtures.base(imported))));
        Assert.assertEquals(1, EqualizerFixtures.xupmix(EqualizerFixtures.state(imported)));
        Assert.assertEquals(1, EqualizerFixtures.xupmix(EqualizerFixtures.base(imported)));
        Assert.assertEquals(EqualizerFixtures.asCustom(EqualizerFixtures.curve(mismatched)),
                EqualizerFixtures.curve(EqualizerFixtures.state(imported)));
        Assert.assertEquals(EqualizerFixtures.state(imported), EqualizerFixtures.state(this.store.load().get(0)));
    }

    @Test
    public void importsLegacySinglePresetWithoutInventingXupmix() throws Exception {
        EqualizerCurve curve = EqualizerFixtures.withGain(EqualizerFixtures.curve(movie()), 4, 14);
        EqualizerPreset imported = this.transfer
            .importDocument(EqualizerFixtures.legacyJson("Legacy", curve).toString())
            .get(0);
        Assert.assertEquals(EqualizerFixtures.CUSTOM_MODE,
                EqualizerFixtures.mode(EqualizerFixtures.curve(EqualizerFixtures.state(imported))));
        Assert.assertEquals(-1, EqualizerFixtures.xupmix(EqualizerFixtures.state(imported)));
        Assert.assertEquals(-1, EqualizerFixtures.xupmix(EqualizerFixtures.base(imported)));
    }

    @Test
    public void exportsEveryPresetWithoutLocalSelectionOrIds() throws Exception {
        SoundState base = movie();
        EqualizerPreset first = EqualizerFixtures.createCustom(this.store, "Movie", base, base);
        EqualizerFixtures.createCustom(this.store, "Movie", base, EqualizerFixtures.withXupmix(base, 0));
        EqualizerFixtures.setCurrent(this.store, first.id);
        String document = this.transfer.exportDocument();
        List<EqualizerPresetFile> exported = EqualizerPresetBundleFile.read(document);
        Assert.assertEquals(2, exported.size());
        Assert.assertEquals(base, exported.get(0).state);
        Assert.assertEquals(EqualizerFixtures.withXupmix(base, 0), exported.get(1).state);
        Assert.assertFalse(document.contains(first.id));
        Assert.assertFalse(new JSONObject(document).has("current"));
    }

    @Test
    public void reportsRejectedPresetWhileImportingValidPresetAtomically() throws Exception {
        EqualizerPreset original = EqualizerFixtures.createCustom(this.store, "Movie", movie(), movie());
        EqualizerPreset preset = EqualizerFixtures.preset("Imported", movie(), "Movie", movie());
        JSONObject document = EqualizerPresetBundleFile.json(Arrays.asList(preset, preset));
        document.getJSONArray("presets").put(1, new JSONObject().put("name", "Rejected"));
        EqualizerPresetTransfer.ImportResult result = this.transfer.importDocumentWithReport(document.toString());
        Assert.assertEquals(1, result.imported.size());
        Assert.assertEquals(1, result.rejected.size());
        Assert.assertEquals(2, result.rejected.get(0).position);
        Assert.assertEquals("Rejected", result.rejected.get(0).name);
        Assert.assertEquals(2, this.store.load().size());
        Assert.assertEquals(original.id, EqualizerFixtures.current(this.store));
    }

    @Test
    public void reportsInvalidSinglePresetWithoutWriting() throws Exception {
        JSONObject document = EqualizerFixtures.legacyJson("Broken", EqualizerFixtures.curve(movie()));
        document.getJSONArray("gainsTenthsDb").put(4, 99);
        EqualizerPresetTransfer.ImportResult result = this.transfer.importDocumentWithReport(document.toString());
        Assert.assertTrue(result.imported.isEmpty());
        Assert.assertEquals(1, result.rejected.size());
        Assert.assertEquals("Broken", result.rejected.get(0).name);
        Assert.assertEquals(EqualizerPresetBundleFile.RejectionReason.INVALID_SOUND_STATE,
                result.rejected.get(0).reason);
        Assert.assertTrue(this.store.load().isEmpty());
    }

    @Test(expected = JSONException.class)
    public void rejectsWrongFileMarker() throws Exception {
        JSONObject document = EqualizerFixtures.legacyJson("Other", EqualizerFixtures.curve(movie()));
        document.put("format", "other-presets");
        this.transfer.importDocumentWithReport(document.toString());
    }

    @Test(expected = JSONException.class)
    public void rejectsNewerFileVersion() throws Exception {
        JSONObject document = EqualizerPresetBundleFile
            .json(Collections.singletonList(EqualizerFixtures.preset("Imported", movie(), "Movie", movie())));
        document.put("formatVersion", 2);
        this.transfer.importDocumentWithReport(document.toString());
    }

    @Test
    public void countsIgnoredFieldsFromBundleAndAcceptedPresets() throws Exception {
        EqualizerPreset preset = EqualizerFixtures.preset("Imported", movie(), "Movie", movie());
        JSONObject document = EqualizerPresetBundleFile.json(Collections.singletonList(preset));
        document.put("future", true);
        document.getJSONArray("presets").getJSONObject(0).put("futureSound", true);
        EqualizerPresetTransfer.ImportResult result = this.transfer.importDocumentWithReport(document.toString());
        Assert.assertEquals(1, result.imported.size());
        Assert.assertEquals(2, result.ignoredFields);
        Assert.assertTrue(result.rejected.isEmpty());
    }

    @Test
    public void keepsStoreWhenEveryPresetIsRejected() throws Exception {
        EqualizerPreset original = EqualizerFixtures.createCustom(this.store, "Movie", movie(), movie());
        EqualizerPreset preset = EqualizerFixtures.preset("Imported", movie(), "Movie", movie());
        JSONObject document = EqualizerPresetBundleFile.json(Collections.singletonList(preset));
        document.getJSONArray("presets").put(0, new JSONObject());
        EqualizerPresetTransfer.ImportResult result = this.transfer.importDocumentWithReport(document.toString());
        Assert.assertTrue(result.imported.isEmpty());
        Assert.assertEquals(1, result.rejected.size());
        Assert.assertEquals(1, this.store.load().size());
        Assert.assertEquals(original.id, EqualizerFixtures.current(this.store));
    }

    @Test
    public void rejectsCollectionBeyondRemainingCapacityAtomically() throws Exception {
        EqualizerPreset original = EqualizerFixtures.createCustom(this.store, "Movie", movie(), movie());
        EqualizerPreset preset = EqualizerFixtures.preset("Imported", movie(), "Movie", movie());
        EqualizerPreset[] imports = new EqualizerPreset[64];
        Arrays.fill(imports, preset);
        String document = EqualizerPresetBundleFile.json(Arrays.asList(imports)).toString();
        try {
            this.transfer.importDocument(document);
            Assert.fail("Collection exceeded preset limit");
        } catch (IOException ex) {
            Assert.assertEquals(1, this.store.load().size());
            Assert.assertEquals(original.id, this.store.load().get(0).id);
            Assert.assertEquals(original.id, EqualizerFixtures.current(this.store));
        }
    }

    private static SoundState movie() {
        return EqualizerFixtures.state(EqualizerFixtures.curve(1, new int[] { 30, 40, 20, 10, 0, 10, 10, 0, -20, -20 }),
                1);
    }

}

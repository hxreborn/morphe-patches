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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class PatchCatalogTest {

    private static final String CATALOG = "Show event icons\tShows an icon.\nAMOLED dark theme\tPure black.\n"
            + "disable analytics\t\nMaterial You accent\tSystem palette.";

    private static PatchCatalog catalog() {
        return PatchCatalog.parse(CATALOG,
                new HashSet<>(Arrays.asList("AMOLED dark theme", "Show event icons", "Unknown patch")));
    }

    @Test
    public void splitsByAppliedNamesAlphabetically() {
        PatchCatalog catalog = catalog();

        Assertions.assertThat(catalog.applied())
            .extracting((entry) -> entry.name)
            .containsExactly("AMOLED dark theme", "Show event icons");
        Assertions.assertThat(catalog.notApplied())
            .extracting((entry) -> entry.name)
            .containsExactly("disable analytics", "Material You accent");
    }

    @Test
    public void keepsDescriptionsAndAllowsEmptyOnes() {
        PatchCatalog catalog = catalog();

        Assertions.assertThat(catalog.applied().get(0).description).isEqualTo("Pure black.");
        Assertions.assertThat(catalog.notApplied().get(0).description).isEmpty();
    }

    @Test
    public void countsTotalAndSummary() {
        PatchCatalog catalog = catalog();

        Assertions.assertThat(catalog.total()).isEqualTo(4);
        Assertions.assertThat(catalog.summary()).isEqualTo("2 of 4 applied");
    }

    @Test
    public void copyTextListsBothSections() {
        String text = catalog().copyText("Pepper 8.22.05", "1.94.0-dev.9", Collections.emptyMap());

        Assertions.assertThat(text)
            .isEqualTo("Pepper 8.22.05\nhxreborn patches 1.94.0-dev.9\nApplied (2)\n"
                    + "- AMOLED dark theme\n- Show event icons\nNot applied (2)\n- disable analytics\n"
                    + "- Material You accent");
    }

    @Test
    public void copyTextAddsTheSwitchState() {
        Map<String, String> stateLabels = new HashMap<>();
        stateLabels.put("AMOLED dark theme", "On");
        stateLabels.put("Show event icons", "Off");

        String text = catalog().copyText("Pepper 8.22.05", "1.94.0-dev.9", stateLabels);

        Assertions.assertThat(text).contains("\n- AMOLED dark theme: On\n- Show event icons: Off\n");
    }

    @Test
    public void copyTextOmitsEmptySection() {
        PatchCatalog catalog = PatchCatalog.parse("One\tfirst", new HashSet<>(Arrays.asList("One")));

        Assertions.assertThat(catalog.copyText("App 1", "2.0", Collections.emptyMap()))
            .isEqualTo("App 1\nhxreborn patches 2.0\nApplied (1)\n- One");
    }

    @Test
    public void nullAndBlankCatalogsAreEmpty() {
        Assertions.assertThat(PatchCatalog.parse(null, null).total()).isZero();
        Assertions.assertThat(PatchCatalog.parse("\n\t\n  \n", new HashSet<>()).total()).isZero();
    }

    @Test
    public void nullAppliedNamesMeansNothingApplied() {
        PatchCatalog catalog = PatchCatalog.parse("One\tfirst", null);

        Assertions.assertThat(catalog.applied()).isEmpty();
        Assertions.assertThat(catalog.notApplied()).hasSize(1);
    }

}

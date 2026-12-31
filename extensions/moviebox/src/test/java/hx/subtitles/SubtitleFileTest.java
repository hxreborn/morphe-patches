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
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.assertj.core.api.Assertions;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class SubtitleFileTest {

    private static final String PERSIAN = "1\r\n00:00:01,000 --> 00:00:02,000\r\nسلام دنیا، پنجره\r\n";

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void readsUtf8AndWindows1256Alike() throws IOException {
        // given
        String windowsText = PERSIAN.replace('ی', 'ي');

        // when
        String utf8 = saved(windowsText.getBytes(StandardCharsets.UTF_8));
        String windows = saved(windowsText.getBytes(Charset.forName("windows-1256")));

        // then
        Assertions.assertThat(utf8).contains("سلام دنيا، پنجره");
        Assertions.assertThat(windows).isEqualTo(utf8);
    }

    @Test
    public void readsUtf16() throws IOException {
        Assertions.assertThat(saved(("\uFEFF" + PERSIAN).getBytes(StandardCharsets.UTF_16LE)))
            .contains("سلام دنیا، پنجره");
    }

    @Test
    public void readsWesternWindowsText() throws IOException {
        // given
        byte[] content = "00:00:01,000 --> 00:00:02,000\nEl niño soñó".getBytes(Charset.forName("windows-1252"));

        // then
        Assertions.assertThat(saved(content)).contains("El niño soñó");
    }

    @Test
    public void emptyAndBrokenFilesHaveNoSubtitles() {
        // given
        byte[] broken = new byte[1024];
        for (int index = 0; index < broken.length; index++) {
            broken[index] = (byte) index;
        }

        // then
        Assertions.assertThat(SubtitleFile.parse("a.srt", new byte[0]).hasCues()).isFalse();
        Assertions.assertThat(SubtitleFile.parse("a.srt", broken).hasCues()).isFalse();
        Assertions.assertThat(SubtitleFile.parse("a.srt", PERSIAN.getBytes(StandardCharsets.UTF_8)).hasCues()).isTrue();
    }

    @Test
    public void namesTheFileWithoutItsExtension() {
        Assertions.assertThat(SubtitleFile.parse("Moana.fa.SRT", new byte[0]).name).isEqualTo("Moana.fa");
        Assertions.assertThat(SubtitleFile.parse("Moana", new byte[0]).name).isEqualTo("Moana");
    }

    @Test
    public void changedFileGetsAnotherId() {
        // given
        SubtitleFile first = SubtitleFile.parse("a.srt", PERSIAN.getBytes(StandardCharsets.UTF_8));
        SubtitleFile changed = SubtitleFile.parse("a.srt",
                PERSIAN.replace("دنیا", "ایران").getBytes(StandardCharsets.UTF_8));

        // then
        Assertions.assertThat(first.idFor("video"))
            .isEqualTo(first.idFor("video"))
            .isNotEqualTo(changed.idFor("video"))
            .isNotEqualTo(first.idFor("other video"));
    }

    private String saved(byte[] content) throws IOException {
        File file = SubtitleFile.parse("a.srt", content).save(this.folder.getRoot(), "id");
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

}

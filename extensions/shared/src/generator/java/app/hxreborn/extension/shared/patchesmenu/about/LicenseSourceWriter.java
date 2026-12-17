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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class LicenseSourceWriter {

    private static final String PACKAGE = LicenseSourceWriter.class.getPackage().getName();

    private static final String ELEMENT_SEPARATOR = ",\n";

    private static final String INDENT = "            ";

    private static final String NESTED_INDENT = INDENT + "    ";

    private static final char LAST_PRINTABLE = '~';

    private LicenseSourceWriter() {
    }

    public static void main(String[] args) throws IOException {
        String license = read(Paths.get(args[0]));
        String notice = read(Paths.get(args[1]));
        Path directory = Paths.get(args[2]).resolve(PACKAGE.replace('.', '/'));
        Files.createDirectories(directory);
        Files.write(directory.resolve("LicenseText.java"), licenseText(license).getBytes(StandardCharsets.UTF_8));
        Files.write(directory.resolve("NoticeEntries.java"), noticeEntries(notice).getBytes(StandardCharsets.UTF_8));
    }

    static String licenseText(String license) {
        return source("LicenseText", "    static final List<TextParagraph> PARAGRAPHS = "
                + paragraphList(LicenseReflow.paragraphs(license)) + ";\n");
    }

    static String noticeEntries(String notice) {
        NoticeFile file = NoticeFile.parse(notice);
        List<String> sections = new ArrayList<>();
        for (NoticeSection section : file.credits) {
            List<String> entries = new ArrayList<>();
            for (NoticeEntry entry : section.entries) {
                entries.add("new NoticeEntry(" + literal(entry.name) + ", " + literal(entry.license) + ", "
                        + literal(entry.link) + ", " + literal(entry.licenseLink) + ", " + literal(entry.summary)
                        + ")");
            }
            sections.add("new NoticeSection(" + literal(section.title) + ", " + literal(section.stringName) + ", "
                    + list(entries, NESTED_INDENT) + ")");
        }
        return source("NoticeEntries",
                "    static final List<TextParagraph> MORPHE = " + paragraphList(file.morpheNotice) + ";\n\n"
                        + "    static final List<NoticeSection> SECTIONS = " + list(sections, INDENT) + ";\n");
    }

    private static String paragraphList(List<TextParagraph> paragraphs) {
        List<String> elements = new ArrayList<>();
        for (TextParagraph paragraph : paragraphs) {
            elements.add("new TextParagraph(ParagraphStyle." + paragraph.style.name() + ", " + literal(paragraph.text)
                    + ")");
        }
        return list(elements, INDENT);
    }

    private static String list(List<String> elements, String indent) {
        return "Collections.unmodifiableList(Arrays.asList(\n" + indent
                + String.join(ELEMENT_SEPARATOR + indent, elements) + "))";
    }

    private static String source(String className, String fields) {
        return "package " + PACKAGE + ";\n\nimport java.util.Arrays;\nimport java.util.Collections;\n"
                + "import java.util.List;\n\nfinal class " + className + " {\n\n" + fields + "\n    private "
                + className + "() {\n    }\n\n}\n";
    }

    static String literal(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder text = new StringBuilder("\"");
        for (char character : value.toCharArray()) {
            if (character == '\\' || character == '"') {
                text.append('\\').append(character);
            } else if (character == '\n') {
                text.append("\\n");
            } else if (character < ' ' || character > LAST_PRINTABLE) {
                text.append(String.format("\\u%04x", (int) character));
            } else {
                text.append(character);
            }
        }
        return text.append('"').toString();
    }

    private static String read(Path path) throws IOException {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

}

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
(function () {
  var sheet = new CSSStyleSheet();
  sheet.replaceSync(`
    :root,
    [data-theme] {
      --color-white: recolor(#ffffff);
      --color-black: recolor(#000000);
      --color-cold-gray-50: recolor(#f9f9f9);
      --color-cold-gray-100: recolor(#f2f2f2);
      --color-cold-gray-150: recolor(#ebebeb);
      --color-cold-gray-200: recolor(#dbdbdb);
      --color-cold-gray-250: recolor(#c9c9c9);
      --color-cold-gray-300: recolor(#b8b8b8);
      --color-cold-gray-350: recolor(#a8a8a8);
      --color-cold-gray-400: recolor(#9c9c9c);
      --color-cold-gray-450: recolor(#8c8c8c);
      --color-cold-gray-500: recolor(#808080);
      --color-cold-gray-550: recolor(#707070);
      --color-cold-gray-600: recolor(#636363);
      --color-cold-gray-650: recolor(#555555);
      --color-cold-gray-700: recolor(#464646);
      --color-cold-gray-750: recolor(#303030);
      --color-cold-gray-800: recolor(#222222);
      --color-cold-gray-850: recolor(#131313);
      --color-cold-gray-900: recolor(#000000);
      --color-cold-gray-950: recolor(#000000);
      --color-tv-blue-50: recolor(#e3effd);
      --color-tv-blue-100: recolor(#bbd9fb);
      --color-tv-blue-200: recolor(#90bff9);
      --color-tv-blue-300: recolor(#5b9cf6);
      --color-tv-blue-400: recolor(#3179f5);
      --color-tv-blue-500: recolor(#2962ff);
      --color-tv-blue-600: recolor(#1e53e5);
      --color-tv-blue-700: recolor(#1848cc);
      --color-tv-blue-800: recolor(#143eb2);
      --color-tv-blue-900: recolor(#0c3299);
      --color-tv-blue-a100: recolor(#82b1ff);
      --color-tv-blue-a200: recolor(#448aff);
      --color-tv-blue-a700: recolor(#143a87);
      --color-tv-blue-a800: recolor(#142e61);
      --color-tv-blue-a900: recolor(#132042);
      --color-buy: #2962ff;
      --color-post-market: #2962ff;
    }
  `);
  document.adoptedStyleSheets = document.adoptedStyleSheets.concat(sheet);
})();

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
const fs = require('fs');
const assert = require('assert');
const js = fs.readFileSync(__dirname + '/../../main/js/amoled-webview.js', 'utf8');

const head = { children: [], appendChild(node) { head.children.push(node); } };
global.document = {
  head,
  documentElement: {},
  getElementById: id => head.children.find(node => node.id === id) || null,
  createElement: () => ({ tagName: 'STYLE' }),
};

eval(js);
eval(js);

assert.strictEqual(head.children.length, 1, 'stylesheet injected once');
const styleNode = document.getElementById('hx-amoled');
assert(styleNode.textContent.includes('html,body,'), 'page canvas blackened before the settings render');
assert(styleNode.textContent.includes('.mobile-settings.mobile-settings'), 'settings canvas targeted');
assert(styleNode.textContent.includes('background-color:#000000'), 'page background changed to black');
assert(!styleNode.textContent.includes('--background-'), 'raised surface tokens left unchanged');
console.log('PASS');

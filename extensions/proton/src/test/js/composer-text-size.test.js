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
const js = fs.readFileSync(__dirname + '/../../main/js/composer-text-size.js', 'utf8');

const SIZE_OF_UPPER = { fontSize: '14px', fontFamily: 'Arial', display: 'block' };
const STYLE_OF_LOWER = 'color: red';

global.Node = { ELEMENT_NODE: 1, TEXT_NODE: 3 };
global.Text = class {
  constructor(data) {
    Object.assign(this, { nodeType: Node.TEXT_NODE, data, textContent: data, previousSibling: null });
  }
};

function block(text, style) {
  const attributes = { style };
  const node = {
    nodeType: Node.ELEMENT_NODE,
    getAttribute: name => attributes[name],
    setAttribute: (name, value) => { attributes[name] = value; },
    removeAttribute: name => { attributes[name] = null; },
    contains: () => false,
  };
  node.childNodes = [Object.assign(new Text(text), { parentNode: node })];
  return node;
}

const listeners = {};
global.document = { getElementById: () => ({ addEventListener: (type, listener) => { listeners[type] = listener; } }) };
global.getComputedStyle = () => SIZE_OF_UPPER;
const line = Object.assign(new Text('firstsecond'), {
  appendData(data) { this.data += data; },
});
Object.defineProperty(line, 'length', { get: () => line.data.length });
const selection = { anchorNode: line, anchorOffset: 5, isCollapsed: true, collapse: (...caret) => { selection.caret = caret; } };
global.getSelection = () => selection;
global.updateCaretPosition = () => {
  line.nextSibling = Object.assign(new Text(line.data.slice(5)), { remove: () => { line.nextSibling = null; } });
  line.data = line.data.slice(0, 5);
};
eval(js);

function edit(upper, startOffset, lower, collapsed = false) {
  const range = { startContainer: upper.childNodes[0], startOffset, endContainer: lower.childNodes[0], endOffset: 0, collapsed };
  listeners.beforeinput({ getTargetRanges: () => [range] });
}

const upper = block('first', null);
const lower = block('second', STYLE_OF_LOWER);
edit(upper, 5, lower);
assert(lower.getAttribute('style').startsWith(STYLE_OF_LOWER), 'own style kept during the edit');
assert(lower.getAttribute('style').includes('font-size:14px!important'), 'lower line takes the size of the upper line');
assert.strictEqual(upper.getAttribute('style'), null, 'upper line untouched');
listeners.input();
assert.strictEqual(lower.getAttribute('style'), STYLE_OF_LOWER, 'style restored before the draft is saved');

const plain = block('second', null);
edit(upper, 5, plain);
listeners.input();
assert.strictEqual(plain.getAttribute('style'), null, 'no empty style attribute left');

edit(upper, 0, lower);
assert.strictEqual(lower.getAttribute('style'), STYLE_OF_LOWER, 'line moved into an empty line keeps its size');
edit(lower, 3, lower);
assert.strictEqual(lower.getAttribute('style'), STYLE_OF_LOWER, 'edit inside one line changes nothing');

updateCaretPosition();
assert.strictEqual(line.data, 'firstsecond', 'text split by the caret measurement is joined again');
assert.deepStrictEqual(selection.caret, [line, 5], 'caret reset, so the next key replaces nothing');
console.log('PASS');

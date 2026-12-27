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
import { spawnSync } from 'node:child_process'
import { generateNotes as generateRawNotes } from '@semantic-release/release-notes-generator'

const TIMEOUT_MS = 60_000
const COMMIT_LINK = /\/commit\/[0-9a-f]+/g

const commitLinksByLine = notes => JSON.stringify(notes.split('\n').map(line => line.match(COMMIT_LINK)))

export async function generateNotes(pluginConfig, context) {
  const rawNotes = await generateRawNotes(pluginConfig, context)
  const { status, error, stdout, stderr } = spawnSync('python3', ['.github/scripts/release/changelog_apps.py'], {
    cwd: context.cwd,
    env: context.env,
    input: rawNotes,
    encoding: 'utf8',
    timeout: TIMEOUT_MS,
  })
  if (stderr) context.stderr.write(stderr)
  if (status === 0 && commitLinksByLine(stdout) === commitLinksByLine(rawNotes)) return stdout
  context.stderr.write(`::warning::Release notes do not name their apps: ${error?.message ?? `exit code ${status}`}\n`)
  return rawNotes
}

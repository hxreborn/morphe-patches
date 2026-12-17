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
import { execFileSync } from 'node:child_process'
import { appendFileSync, mkdtempSync, readFileSync, rmSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { pathToFileURL } from 'node:url'
import semanticRelease from 'semantic-release'

const channel = process.env.GITHUB_REF_NAME === 'main' ? 'main' : 'dev'
const config = JSON.parse(readFileSync('.releaserc', 'utf8'))
const analyzer = config.plugins.find(plugin => plugin[0] === '@semantic-release/commit-analyzer')
if (!analyzer) throw new Error('Missing release commit analyzer')

const workspace = process.cwd()
const checkout = mkdtempSync(join(tmpdir(), 'bundle-version-'))
const git = (...args) => execFileSync('git', ['-C', checkout, ...args], { stdio: 'inherit' })
try {
  git('clone', '--quiet', '--shared', '--no-checkout', workspace, '.')
  git('switch', '--quiet', '--detach', process.env.GITHUB_SHA)
  git('fetch', '--quiet', '--no-tags', workspace, '+refs/remotes/origin/main:refs/heads/main',
    '+refs/remotes/origin/dev:refs/heads/dev', '+refs/notes/*:refs/notes/*')
  git('switch', '--quiet', '-C', channel)
  const release = await semanticRelease({
    branches: config.branches,
    repositoryUrl: pathToFileURL(join(checkout, '.git')).href,
    dryRun: true,
    ci: false,
    plugins: [analyzer],
  }, { cwd: checkout, env: { PATH: process.env.PATH, HOME: process.env.HOME } })
  const current = /^version\s*=\s*(\S+)$/m.exec(readFileSync('gradle.properties', 'utf8'))[1]
  appendFileSync(process.env.GITHUB_OUTPUT, `version=${release?.nextRelease?.version ?? current}\n`)
} finally {
  rmSync(checkout, { recursive: true, force: true })
}

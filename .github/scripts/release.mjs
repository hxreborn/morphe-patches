import { appendFileSync } from 'node:fs'

export function publish(_config, { env, nextRelease, lastRelease }) {
  appendFileSync(env.GITHUB_OUTPUT, [
    'new_release_tagged=true',
    `new_release_git_tag=${nextRelease.gitTag}`,
    `last_release_git_tag=${lastRelease.gitTag ?? ''}`,
    '',
  ].join('\n'))
  return false
}

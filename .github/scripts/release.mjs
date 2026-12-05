import { appendFileSync } from 'node:fs'
import semanticRelease from 'semantic-release'

const release = await semanticRelease()
if (release?.nextRelease?.version) {
  appendFileSync(process.env.GITHUB_OUTPUT, [
    'new_release_published=true',
    `new_release_git_tag=${release.nextRelease.gitTag}`,
    `last_release_git_tag=${release.lastRelease?.gitTag ?? ''}`,
    '',
  ].join('\n'))
}

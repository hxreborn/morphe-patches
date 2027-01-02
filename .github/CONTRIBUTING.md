# Contributing

Pull requests are welcome. You're also welcome to ask first, in an [issue](https://github.com/hxreborn/morphe-patches/issues/new/choose) or in [Discussions](https://github.com/hxreborn/morphe-patches/discussions), especially before a new patch or a bigger change.

- **Target `dev`.** Work on a branch in your fork, with one patch or fix per pull request and no unrelated files.
- **Use semantic commits** that name the app, for the pull request title too:
  - `feat(Metronome Beats): add Remove ads patch`
  - `fix(Proton VPN - Floating navigation bar): match stock Home scrolling`
- **Test it.** Build with `./gradlew buildAndroid`, patch a supported version of the app with `--validate` in the Morphe CLI, then try the change on a device or emulator.
- **Fill in the pull request template.**

For patch code, follow [Morphe's patch guidelines](https://github.com/MorpheApp/morphe-patches/blob/main/CONTRIBUTING.md#patch-guidelines).

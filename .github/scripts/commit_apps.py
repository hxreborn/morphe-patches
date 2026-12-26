# Adapted from https://github.com/hyzor/hyzor-morphe-patches/blob/cee4abe46840812b6f9b1817ef0ad654d444127e/.github/scripts/shared_change_notes.py (GPL-3.0)

import io
import re
import subprocess
import tarfile

LIBRARY_VERSIONS = "gradle/libs.versions.toml"
PATCH_SOURCES = "patches/src/main/kotlin/app/morphe/patches"
COMPATIBILITIES = f"{PATCH_SOURCES}/shared/compat/AppCompatibilities.kt"
SHIPPED_SOURCE = re.compile(r"^(?:patches|extensions/.+)/src/main/")
COMPATIBILITY = re.compile(r"^    val (\w+) = (.*?)(?=^    val |\Z)", re.MULTILINE | re.DOTALL)
PACKAGE_NAME = re.compile(r'packageName = "([^"]+)"')
CONSTANT = re.compile(r"\b[A-Z][A-Z0-9_]+\b")
COMPATIBILITY_USE = re.compile(r"\bAppCompatibilities\.(\w+)")
PACKAGE = re.compile(r"^package (\S+)", re.MULTILINE)
IMPORT = re.compile(r"^import (\S+)", re.MULTILINE)
WORD = re.compile(r"\w+")
DECLARATION = re.compile(
    r"^(?:@\S+ )*(?!private )(?:[a-z]+ )*?(?:val|var|fun|object|class|interface|typealias) "
    r"(?:<[^>]*> )?(?:[\w.<>?*, ]+\.)?(\w+)",
    re.MULTILINE,
)


class PatchSource:

    def __init__(self, text):
        package = PACKAGE.search(text)
        self.package = package.group(1) if package else ""
        self.imports = set(IMPORT.findall(text))
        self.imports |= {name.rpartition(".")[0] for name in self.imports}
        self.words = set(WORD.findall(text))
        self.declarations = set(DECLARATION.findall(text))
        self.qualified_declarations = {f"{self.package}.{name}" for name in self.declarations}
        self.compatibilities = set(COMPATIBILITY_USE.findall(text))

    def uses(self, other):
        return bool(self.imports & other.qualified_declarations
                    or self.package == other.package and self.words & other.declarations)


def compatibility_packages(text):
    packages = {}
    for name, value in COMPATIBILITY.findall(text):
        members = (packages.get(member, set()) for member in CONSTANT.findall(value))
        packages[name] = set(PACKAGE_NAME.findall(value)) or set().union(*members)
    return packages


class PatchTree:

    def __init__(self, texts):
        self.compatibilities = compatibility_packages(texts[COMPATIBILITIES])
        self.sources = {path: PatchSource(text) for path, text in texts.items() if path != COMPATIBILITIES}
        self.users_by_path = {}

    def direct_users(self, used):
        if used not in self.users_by_path:
            self.users_by_path[used] = {path for path, source in self.sources.items()
                                        if source.uses(self.sources[used])}
        return self.users_by_path[used]

    def declared_packages(self, paths):
        return set().union(*(self.compatibilities.get(name, set()) for path in paths
                             for name in self.sources[path].compatibilities))

    def packages_of_single_app_folder(self, path):
        folder = path.removeprefix(f"{PATCH_SOURCES}/").split("/")[0]
        packages = self.declared_packages(source for source in self.sources
                                          if source.startswith(f"{PATCH_SOURCES}/{folder}/"))
        return packages if len(packages) == 1 else set()

    def packages_using(self, changed):
        if changed not in self.sources:
            return set()
        reached = {changed}
        pending = [changed]
        while pending:
            users = self.direct_users(pending.pop()) - reached
            reached |= users
            pending += users
        return self.declared_packages(reached) or self.packages_of_single_app_folder(changed)


def git(*args):
    return subprocess.run(["git", *args], check=True, stdout=subprocess.PIPE).stdout


def commit_packages(commit):
    changed = git("diff-tree", "--no-commit-id", "--name-only", "--diff-filter=d", "-r", commit).decode().splitlines()
    if LIBRARY_VERSIONS in changed:
        return set(), False
    with tarfile.open(fileobj=io.BytesIO(git("archive", commit, PATCH_SOURCES))) as archive:
        tree = PatchTree({member.name: archive.extractfile(member).read().decode("utf-8")
                          for member in archive if member.name.endswith(".kt")})
    packages = [tree.packages_using(path) for path in changed if SHIPPED_SOURCE.match(path)]
    return set().union(*packages), bool(packages) and all(packages)

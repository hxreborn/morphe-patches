import re
import subprocess
import sys

CLOSING = re.compile(r"\b(?:close[sd]?|fix(?:e[sd])?|resolve[sd]?):?\s+(\S+?)?#(\d+)\b", re.I)


def closing_subjects(repo, revisions):
    log = subprocess.check_output(["git", "log", "-z", "--format=%B", revisions, "--"], text=True)
    subjects = {}
    for message in log.split("\0"):
        for owner_repo, number in CLOSING.findall(message):
            if owner_repo.casefold() == repo.casefold() or not owner_repo:
                subjects.setdefault(int(number), []).append(message.splitlines()[0])
    return subjects


if __name__ == "__main__":
    for number in sorted(closing_subjects(sys.argv[1], sys.argv[2])):
        print(number)

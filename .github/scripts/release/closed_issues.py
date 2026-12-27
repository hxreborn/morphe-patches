import re
import subprocess
import sys

CLOSING = re.compile(r"\b(?:close[sd]?|fix(?:e[sd])?|resolve[sd]?):?\s+(\S+?)?#(\d+)\b", re.I)
REFERENCING = re.compile(r"\b(?:refs?|references?):?\s+(\S+?)?#(\d+)\b", re.I)


def issue_subjects(repo, revisions, keywords=CLOSING):
    log = subprocess.check_output(["git", "log", "-z", "--format=%B", revisions, "--"], text=True)
    subjects = {}
    for message in log.split("\0"):
        for owner_repo, number in keywords.findall(message):
            if owner_repo.casefold() == repo.casefold() or not owner_repo:
                subjects.setdefault(int(number), []).append(message.splitlines()[0])
    return subjects


if __name__ == "__main__":
    for number in sorted(issue_subjects(sys.argv[1], sys.argv[2])):
        print(number)

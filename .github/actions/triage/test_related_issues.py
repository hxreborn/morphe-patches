import json
import subprocess
import unittest
from unittest.mock import patch

from related_issues import suggestions


class RelatedIssuesTest(unittest.TestCase):
    def test_unrelated_reports_are_not_suggested(self):
        cases = [
            (1251, 'feat(Proton Pass): Add clone patch', 'Proton Pass',
             'Add a clone patch for Proton Pass so users can install and run a cloned instance alongside the standard Proton Pass app without package name conflicts.\n\nExpected behavior:\n1. Distinct Package Identity: Generate a separate package name and clear app distinction so the cloned build does not overwrite or collide with the original Proton Pass installation.\n2. Independent Sessions & Local State: Allow the cloned instance to maintain its own separate account session, vault cache, and local settings without interfering with the primary app.',
             [(90, 'feat(Proton Pass): Add custom accent colors and patch settings')]),
            (1242, 'feat(Viber): Keep messages deleted by sender', 'Viber',
             'Add a patch that prevents messages from being removed locally when the sender uses "Delete for everyone".',
             [(1096, 'bug(Viber): Does not display message\'s content in notification, only "Check for new messages"'), (667, 'feat(Viber): Remove ChatGPT from search and Settings')]),
            (1232, 'bug(Proton Pass): Organize Vaults button overlaps system navigation bar', 'Proton Pass',
             'Instead Organize Vaults was in the Position where System navigation bar sits on',
             [(1094, 'feat(Proton Pass): Enable Sentinel'), (675, 'feat(Proton Pass & Proton VPN): Proton VPN & Proton Pass Floating Bar'), (1049, 'feat(Proton Pass): Allow multiple free accounts')]),
            (702, "bug(Proton VPN): ProtonVPN doesn't add locations to excluded list", 'Proton VPN',
             "Location exclusion doesn't work", [(352, '[Bug]: Proton VPN not patching'), (695, '[Bug]: Proton VPN Disable Telemetry does not suddenly work'), (696, '[Not working]: Proton VPN Crashing as soon as you open')]),
            (373, 'bug(Proton Mail): Mobile signature patch fails to find the default signature', 'Proton Mail',
             'Basically one patch for latest version of Proton Mail was unable to find the the default mobile signature',
             [(180, '[Bug]: Proton Mail auto trash delete'), (49, '[Bug] Error when patching Proton Mail'), (191, '[Not working]: ISSUE 180-reopen')]),
        ]
        for number, title, app, description, candidates in cases:
            with self.subTest(issue=number):
                result = [{'number': n, 'title': t, 'state': 'open'} for n, t in candidates]
                completed = subprocess.CompletedProcess([], 0, stdout=json.dumps(result))
                body = f'### Feature description\n\n{description}\n\n### Actual behaviour\n\n{description}'
                with patch('related_issues.subprocess.run', return_value=completed):
                    matches, _ = suggestions({'number': number, 'title': title, 'body': body}, app, 'feature', 'example/repo')
                self.assertEqual([], matches)

    def test_same_title_is_suggested(self):
        candidate = {'number': 1, 'title': 'bug(Proton Pass): Organize vaults overlaps navigation bar', 'state': 'open'}
        completed = subprocess.CompletedProcess([], 0, stdout=json.dumps([candidate]))
        with patch('related_issues.subprocess.run', return_value=completed):
            matches, _ = suggestions({'number': 2, 'title': candidate['title'], 'body': ''}, 'Proton Pass', 'bug', 'example/repo')
        self.assertEqual([1], [entry[1]['number'] for entry in matches])

    def test_opposite_symptoms_do_not_match(self):
        candidate = {'number': 1, 'title': 'bug(Proton Pass): Autofill works in Firefox', 'state': 'open'}
        completed = subprocess.CompletedProcess([], 0, stdout=json.dumps([candidate]))
        with patch('related_issues.subprocess.run', return_value=completed):
            matches, _ = suggestions({'number': 2, 'title': 'bug(Proton Pass): Autofill does not work in Firefox',
                                      'body': ''}, 'Proton Pass', 'bug', 'example/repo')
        self.assertEqual([], matches)


if __name__ == '__main__':
    unittest.main()

---
name: rogue-pr
description: Prepare a Forge PR from the active branch. Check local CONTRIBUTING.md, list missing items, then draft a title and description with a standard opening for Rogue-only changes.
---

# Prepare a Forge pull request

Work locally and read-only, without GitHub requests, builds, tests, benchmarks or PR submission.

Read the repository's CONTRIBUTING.md and apply all relevant guidance to the full branch diff. Use `git diff origin-origin/master...HEAD` unless the user specifies another branch or base. Use local evidence and any verification the user reports.

## Findings before submission

List actionable gaps concisely. Flag unrelated changes bundled together and distinguish missing evidence from confirmed problems. Pay particular attention to:

- Comparable before and after numbers for relevant scenarios whenever performance could be affected.
- Screenshots or video for visual or UI changes.
- Build, test and in-game verification results, including reproduction and retesting for bug fixes.
- Disclosure of substantial coding-agent contributions. Name the agent and its known role in the draft unless already credited as a co-author.

If there are no findings, say so. Remind the user to check GitHub for related open issues and PRs unless already confirmed.

## PR title and description

Always provide a short, specific title and a copyable Markdown description, even with outstanding findings. Include applicable evidence and use clear placeholders for missing required details. Never invent results or agent involvement.

If all changes affect only Rogue Commander, including any edits to shared localization files that change only Rogue strings, start the description exactly as follows:

All of the changes in this PR are scoped to the Rogue Commander game mode.

For mixed or shared changes, lead with the problem and who it affects.

Write in plain English for Forge reviewers. Group related changes, such as deck and reward pool updates, by topic. Explain the outcome and decisions that matter for review. Avoid file inventories, copied commit or chat wording, and routine assurances about unchanged behavior.

---
name: rogue-pr
description: Prepare a Forge PR for a local branch. Review the diff against CONTRIBUTING.md, run Checkstyle, compilation and the full Maven test suite, flag gaps, and draft a title and description with verification results.
---

# Prepare a Forge pull request

Work locally. Leave source files and Git state unchanged. Do not query GitHub, submit the PR, run benchmarks or perform manual UI checks.

Read the branch's `CONTRIBUTING.md` and apply its guidance to the full branch diff. Use `git diff origin-origin/master...HEAD` unless the user specifies another branch or base.

## Verify the PR branch

- Confirm the branch, head commit and working tree. If another branch is checked out or local edits could affect the results, use a clean checkout or temporary export of the requested commit. Preserve the developer's work.
- Consult `docs/Development/Build-and-Testing.md`. Unless the user explicitly limits verification, run `mvn -U -B clean test` from the repository root. This single command runs Checkstyle during validation, compiles production and test code, and runs the full Maven test suite. Do not restrict modules, filter tests or skip checks.
- Wait for Maven to finish. Inspect the exit status, reactor summary and current test reports. Track each stage across modules. If Maven stops early, distinguish failures, partial results and checks that never ran.

## Findings before submission

Report failed, blocked or incomplete verification alongside other gaps before the draft. Identify the affected module, file and line or failing test when available. Summarize the diagnostic and suggest the next step. Distinguish environment issues from code failures and avoid attributing failures to the branch without evidence.

Flag unrelated changes bundled together and distinguish missing evidence from confirmed problems. Check for these additional gaps.

- Comparable before and after numbers for relevant scenarios whenever performance could be affected.
- Screenshots or video for visual or UI changes.
- In-game verification, including reproduction and retesting for bug fixes.
- Disclosure of substantial coding-agent contributions. Name the agent and its known role in the draft unless already credited as a co-author.

If there are no findings, say so. Remind the user to check GitHub for related open issues and PRs unless already confirmed.

## PR title and description

Always provide a short, specific title and a copyable Markdown description, even with outstanding findings. Include applicable evidence and use clear placeholders for missing required details. Never invent results or agent involvement.

If all changes affect only Rogue Commander, including any edits to shared localization files that change only Rogue strings, start the description exactly as follows:

All of the changes in this PR are scoped to the Rogue Commander game mode.

For mixed or shared changes, lead with the problem and who it affects.

Write in plain English for Forge reviewers. Group related changes, such as deck and reward pool updates, by topic. Explain the outcome and decisions that matter for review. Avoid file inventories, copied commit or chat wording, and routine assurances about unchanged behavior.

Include a `## Verification` section inside the copyable PR description. Give the command run and separate outcomes for Checkstyle, compilation and the full test suite. Include test totals, failures, errors and skips when available. Label partial counts and briefly explain failures, blockers or omitted checks. Keep developer-reported gameplay checks separate from automated results.

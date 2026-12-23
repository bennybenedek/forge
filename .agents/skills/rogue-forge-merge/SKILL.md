---
name: rogue-forge-merge
description: Merge a user-prepared local master into rogueCommander_dev for standalone Rogue Commander. Use when asked to bring in upstream Forge changes through the project merge script and leave the result staged for manual commit.
---

# Rogue Forge Merge

A bare invocation starts the merge. Keep explanations, reviews and planning requests read-only. Use the user's local `master` as prepared. Never fetch, pull, update branch tips, switch branches, stash, abort, commit or push as part of this workflow.

## Start once

1. Follow the repository's `AGENTS.md` and [merge guide](../../../docs/Development/Rogue-Commander-Merges.md). If resuming after approval, go directly to the conflict step below. For a new merge, check `git status -sb` and `git branch --show-current`. Require a clean `rogueCommander_dev`, including the index and untracked files, with no Git operation in progress. Report any blocker and stop.
2. Record the target with `git rev-parse --verify HEAD` and the source with `git rev-parse --verify refs/heads/master`. Confirm the checked-out merge and validation scripts and `tools/standalone-exclusions.txt` include the standalone Adventure exclusions. Stop if prerequisites are missing.
3. From the repository root in PowerShell 7 or later, run `./tools/merge-upstream.ps1` once. Preserve its output and exit status. Let the script own the merge, exclusions and staged tree checks. Never bypass it with a direct Git merge.

## Inspect the result

Check `git status -sb`, `git rev-parse --verify -q MERGE_HEAD` and `git diff --name-only --diff-filter=U` even if the script failed. Git can print conflicts that the script subsequently resolves by removing excluded files.

- **Already included.** If the script reports success with no open merge and the recorded source is an ancestor of the target, report that local `master` is already merged and stop. Make no claim about remote freshness.
- **Blocked.** For an open merge, require the original branch, unchanged `HEAD` and `MERGE_HEAD` equal to the recorded source. Stop on unexpected state, a failed safeguard or an exclusion error. A rename across the exclusion boundary stops the script before any exclusions are applied, even if conflicts also exist. Report the reason and whether a merge is open. Leave it untouched.
- **Remaining conflicts.** If the script reached its final check and reported unresolved paths, follow the approval step below. This is an expected nonzero exit.
- **Clean merge.** If the script succeeded with the expected open merge and no unresolved paths, proceed directly to validation. Stop and report any other outcome.

## Ask before resolving conflicts

Use [rogue-resolve-mr-conflict](../rogue-resolve-mr-conflict/SKILL.md) explicitly in **read-only assessment mode**. A bare invocation of that skill would resolve and stage files. Explain what each side changed, propose a resolution per file and identify any companion edits, version impact and risks. Ask for explicit approval and end the turn without editing or staging anything further.

After approval, recheck the branch, both recorded commits, unmerged paths and relevant diffs. If the merge or proposed resolution differs from what the user approved, reassess and obtain fresh approval. Follow the conflict skill to resolve and stage only the approved scope. Pause for approval before expanding it. Apply its narrow compile-only verification for Java conflicts unless the user opts out. Do not run full builds, packaging or tests by default.

## Validate and hand off

- Review `git diff --cached` against the original target, including automatically merged changes. Check for regressions in Rogue behavior, desktop and Android packaging, and standalone exclusions. Flag unrelated issues without silently fixing them.
- Apply the repository's `versionCode` rule to the net player-facing changes, including clean merges. Verify the live `origin/rogueCommander` commit with `git ls-remote --heads origin rogueCommander` and read its root `pom.xml`. Compare with the pre-merge and merged versions. Stage a required revision bump once, preserving any higher pending release version. If the baseline cannot be verified or the local version is behind, leave the version unchanged and report the discrepancy. Skip documentation-only bumps.
- Confirm no unmerged paths remain. The script runs the standalone check before and after merging. Rerun `./tools/check-standalone.ps1` after resolutions or any further staging. Run `git diff --cached --check` and inspect final status. Report failed checks as blockers.
- Summarize the source and target commits, new Rogue-relevant changes, exclusions, approved resolutions, version changes, checks performed and remaining risks. State whether the result is ready for manual review or blocked. Leave the merge open and staged for the user to commit.

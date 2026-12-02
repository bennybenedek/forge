---
name: rogue-resolve-mr-conflict
description: Inspect and resolve active Git merge conflicts in the Forge / Rogue Commander project. Use when merging upstream Forge or another branch into standalone Rogue Commander, or when asked to assess the resolution and its effects on Rogue gameplay.
---

# Resolve Rogue Commander merge conflicts

Work on the current branch and merge. A bare invocation means resolve and stage the active conflicts; an explanation, review, or plan request is read-only. Do not start a merge, switch branches, abort, commit, push, or publish unless explicitly requested. Do not use computer-use tools or launch the app; leave manual UI and device checks to the user.

## Understand both sides

- Confirm the repository root, current branch, merge state, and actual unmerged paths with `git status -sb`, `git rev-parse --verify MERGE_HEAD`, and `git diff --name-only --diff-filter=U`. If no active conflicts remain, report that instead of starting another merge. Check the target: standalone Rogue and an upstream Forge follow-up have different requirements.
- For each conflict, compare the base, current side, and incoming side (index stages 1, 2, and 3 where present), including surrounding code and automatically merged changes. Consult earlier commits when intent is unclear. State what each side changed and what should survive; distinguish behavior from style.
- Check callers, fields, imports, tests, and scripts affected by changed contracts, including non-conflicted files and other modules. A public method may have gained an upstream caller outside its conflicted file. Check for duplicate declarations and obsolete references. If the branch is unbuildable, verify the sources and actual compiler diagnostics before blaming the IDE or suggesting modules be deleted.
- For material or cross-module conflicts, describe the file-by-file resolution and any required edits outside the conflict set before implementing. Pause for a decision if the intended behavior is unclear or the necessary scope expands beyond what was agreed.

## Resolve with the smallest compatible change

- On standalone branches, keep intentional Rogue rules and defaults, independent updater/release URLs, Android identity and storage, existing save and progression behavior, and deliberately trimmed UI. Take upstream fixes, compatible style, and new shared contracts when they preserve that behavior. Avoid pulling standalone distribution choices into a Forge-targeted branch.
- Do not use a whole-file side as a shortcut when it would lose compatible work. Keep producer/consumer changes together: engine and script syntax, interfaces and controller bindings, effect registration and lookup, rendered state and selection APIs. Preserve existing save IDs and data paths; do not introduce migrations without approval.
- In shared AI or rules code, check behavior rather than matching method names. For a relevant change, verify the actual decision path, including applicable phase, zones, costs, and settings. Keep existing regression expectations unless an intentional policy change is agreed. A passing scenario in one phase does not verify a reported failure in another.
- Stage only the resolved paths and any agreed companion fixes or required version bump. Leave unrelated staged and unstaged work untouched. Avoid destructive Git commands or layout, configuration, save-data, and cache changes as workarounds.

## Apply the standalone version rule

- For player-facing standalone changes, including merges with other branches, use root `pom.xml` `versionCode`. The published baseline is only the live `origin/rogueCommander` branch, not staging, a local development commit, upstream master, or an older release label.
- Verify the live branch SHA (for example `git ls-remote --heads origin rogueCommander`) and read that commit's POM. Compare the published version with both the committed and working-tree versions. If the working version matches the published one, increment the revision component once; if already higher for the pending release, keep it. If the baseline cannot be verified or the local version is behind it, leave the version unchanged and report the discrepancy rather than guessing. Do not bump for documentation-only work or upstream-targeted follow-ups.

## Verify and report

- Review the resolved diff against both sides. Check for leftover conflict markers and declarations or callers that should no longer exist. Confirm `git diff --name-only --diff-filter=U` is empty after staging and run `git diff --cached --check`. Distinguish unrelated incoming failures from resolution-caused ones; do not silently fix unrelated changes.
- For Java conflict resolutions, honor the repository's narrow compile-only exception unless the user said they will compile or asked not to build. Use the smallest affected Maven reactor; use `test-compile` only if a conflicted Java test must be compiled, without executing tests. For script-only or documentation-only conflicts, use static checks. Do not run tests, package, or add tests unless requested or agreed.
- Report what was kept from each side, any effective version change, and exactly what verification ran. Do not claim gameplay equivalence or Android compatibility from a successful compile. When asked what to test, compare the actual merge result with its first parent (for an active merge, compare the staged result with `HEAD`); prioritize player-visible Rogue regressions and give concrete action/expected-result checks. Avoid reporting changes already present on the standalone side as new.

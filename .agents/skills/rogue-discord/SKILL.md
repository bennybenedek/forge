---
name: rogue-discord
description: Draft player-facing Discord changelogs and Forge PR status announcements for the Rogue Commander project. Use for the current unpushed changes, the next standalone release, or an update based on supplied PRs or screenshots.
---

# Rogue Commander Discord updates

Return a ready-to-paste Discord draft in the chat. A bare invocation or "again" means refresh the changelog for the current committed changes. Treat the task as drafting only unless the user also asks for a version edit or explicitly authorizes posting. Leave manual UI checks to the user.

## Find the changes

- Check the active branch, its upstream, and `git status -sb`. For literal unpushed changes use the active branch's upstream-to-`HEAD` range. For a standalone release changelog use `origin/rogueCommander..HEAD` when the active branch contains that baseline, even if the commits are already pushed to a development branch. Honor an explicitly supplied range, list, or PR set. Do not mix in working-tree changes unless asked. If scope remains ambiguous, provide the draft for the clearly identified range and state the range outside the draft.
- Use first-parent history to identify Forge master merges. Compare the merge's parents and check the actual net diff against the chosen baseline. Upstream commit titles often describe changes already present in standalone Rogue Commander. Leave those out unless the net behavior is newly different. A merge-only batch can still contain Rogue-specific changes. Put those in the main Rogue Commander section.
- Verify what players will notice from the diff and relevant entry points. Check platform, menu path, unlock or trigger conditions, and whether a change affects gameplay or just wording. An implemented control that is never added to the screen is not available. Avoid broad claims based on commit titles or internal code alone.
- For a PR status post, use the supplied cards, screenshots, or PRs as the scope and verify details where available. Open with a line like "These changes are finished on my side and submitted to Forge. I'm hoping the remaining ones get merged soon." Distinguish posted, merged, and released when the status is known. Do not imply a release or promise a merge date.

## Verify the release version

- Use the root `pom.xml` `versionCode` for the player-facing version. The published baseline is only the version at `origin/rogueCommander`. Compare the published value with both the committed and working-tree values so an unpublished bump is counted once.
- For a draft, keep the repo read-only. If player-facing changes are pending and the versions match, flag that the draft needs the next revision number. If using that number in the draft, label it as proposed outside the post. If the local version is already higher, use it for the same release.
- If the user asks for a bump, verify the live branch SHA before editing (for example with `git ls-remote --heads origin rogueCommander` and the matching commit's `pom.xml`). Increase the revision component once if unpublished player-facing changes exist and the working version still matches. Keep an existing unpublished bump. If the published version cannot be verified, leave the file alone and report the uncertainty. Documentation-only changes do not need a bump. Do not commit or push unless asked.

## Write for Discord

- Use a short first-person intro for a PR status post. For a standalone release, use a short opener such as `**@everyone Rogue Commander X.Y.Z** brings ...` when preparing the release announcement. Use accurate release status and respect any requested wording or ping preference.
- Order the main bullets by impact: big changes and new modes, player-facing improvements and UI, new content, bug fixes, balance changes, then small tweaks. Skip empty headings. Give major features enough room to explain unlocks and rules. Keep smaller updates brief.
- End with a short **Also included from Forge master** section if there are general upstream changes. Pick the most useful player-facing updates and group the rest by impact, such as AI, card rules, or match UI. Mention concrete card fixes when they changed in this release. Skip tests, CI, refactors, save implementation details, and unrelated Forge modes unless relevant to the intended audience.
- Use exact feature, card, and setting names. Keep the tone casual and let the post stand on its own. Aim for one Discord message (about 2,000 characters) when practical. Keep version caveats and Git details outside the copy-ready post.

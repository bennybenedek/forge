# AGENTS.md

Agent guidance for this repository.

This repository is a Java 17+ multi-module Maven project (Forge / Rogue Commander fork).

## Sources of truth

- This `AGENTS.md` file contains the primary agent rules for the repository.
- `checkstyle.xml` defines enforced lint checks.
- Build and CI behavior is visible in `.github/workflows/test-build.yaml` and related workflow files.
- No Cursor rules were found (`.cursor/rules/` and `.cursorrules` are absent).
- No Copilot instructions file was found (`.github/copilot-instructions.md` is absent).

## High-priority operating rules

- Do not compile or run builds/tests unless the user explicitly asks.
- When preparing a PR with `rogue-pr`, run `mvn -U -B clean test` on the PR branch unless the user limits or declines verification.
- Exception: when resolving merge conflicts in Java source files, run the narrowest compile-only verification needed for the affected module(s) after resolving the conflicts, unless the user explicitly says not to build. Do not stop at textual conflict resolution if compile errors are still possible from surrounding non-conflict changes.
- Treat the root `pom.xml` `versionCode` as the player-facing release version. The only published baseline is the version pushed to `origin/rogueCommander`; commits or pushes on development branches, master, or other branches do not establish a new baseline.
- Before changing `versionCode`, verify the latest pushed `origin/rogueCommander` version and compare it with the current working-tree version, including any committed but unpublished bump. If player-facing changes are pending and the versions match, increment the revision component once unless a larger bump is requested. If the current version is already higher, keep it for all further changes intended for that release, including local commits, development-branch pushes, and merges. A clean working tree does not justify another bump. Once that version is pushed to `rogueCommander`, subsequent player-facing changes require the next bump.
- If the published baseline cannot be verified, leave `versionCode` unchanged and report the uncertainty rather than guessing. Do not change the version for documentation-only work.
- Do not add unit tests by default. Only add tests when the user explicitly asks for them, or when test additions are part of the agreed implementation plan.
- Do not implement beyond explicit user requirements; if ambiguous, ask one focused question.
- If the user asks for a specific change that appears already done, say so and wait for confirmation before substituting a different change.
- If completing a request appears to require an implementation step that was not in the plan or discussion, stop and discuss it before adding that step.
- If a seemingly small request turns out to require a broad or cross-module implementation (for example touching many files, adding new shared state, changing public/shared method signatures, or plumbing data through UI layers) and there was no preceding plan or implementation discussion, do not implement it automatically. Pause and ask the user to initiate or approve a planning step first.
- Keep changes lean and localized; prefer existing patterns over new abstractions.
- Preserve existing naming conventions when extending code; rename or extend within the established local vocabulary instead of introducing a new conceptual naming pattern for the same behavior.
- Avoid method overloads by default. Prefer one explicit method signature with nullable/empty parameters when appropriate, and only add overloads if the user explicitly wants them or there is a strong established pattern nearby.
- Check nearby code before editing; match the established approach in that package/module.
- Unless the user explicitly specifies otherwise, new or changed views and functions must work on both desktop and Android. Include both platforms in the plan and implementation scope; do not infer a desktop-only exception from an initial file list.
- For UI changes, inspect both desktop and mobile entry points, action handlers, shared localization, persistence, and refresh paths. Before declaring completion, verify that the Android action is reachable and invokes the intended behavior. Leave manual UI checks to the user.
- Before implementing non-trivial Rogue Commander UI/effect plumbing, inspect and follow a nearby established pattern, and do not add new helper methods/classes unless they are in the agreed plan or clearly remove real duplication without hiding ownership boundaries.
- Reuse existing mechanisms for UI, loading, events, persistence, and rendering before adding helpers.
- Avoid changes to shared/core Forge code (`forge-core`, `forge-game`, and generic shared desktop infrastructure) when a Rogue Commander-local fix can solve the issue. Only touch shared/core code when there is no reasonable Rogue-scoped solution, and call that out explicitly.
- Use the least code that correctly solves the task; avoid speculative cleanup or side improvements.
- For bug/AI behavior fixes, keep the reported issue separate from adjacent improvements: state whether a proposed change directly fixes the observed behavior, and do not present risk reduction or cleanup as the root-cause fix.
- For bug/AI behavior fixes, investigate the actual failure mechanism before proposing an implementation plan; if root cause is not confirmed, propose diagnostics or clearly label the plan as exploratory rather than presenting it as the fix.
- Do not add one-time migrations by default. Ask the user for permission before adding any migration, especially if it was not part of the original plan.
- Do not add backward-compatibility, legacy-save compatibility, fallback migration behavior, or similar compatibility code unless the user explicitly asks for it.
- Before releasing a Rogue Commander change that alters saved fields, IDs, ranks, charges, or their interpretation, check how older saves load and behave, and state whether a migration is needed. Add a migration when saved state becomes invalid, loses its effect, or the user requests a change to existing player state; balance changes alone do not require one.
- Do not introduce non-ASCII, mojibake, or typographic symbol replacements into source code, comments, tooltips, or user-facing strings unless the user explicitly asks for them. Preserve existing plain ASCII text by default.
- Preserve each file's existing encoding and BOM state. Do not add, remove, or change BOM/encoding unless the user explicitly asks for it.
- In plans, explicitly name the classes/files expected to change whenever that set is knowable, and during implementation do not expand beyond that set unless the need is explained to the user first.
- Do not introduce noisy class-level static constants or properties for values used in only one method. Keep one-off values local; use local constants/variables inside the method when repeated values improve readability.
- Use proper imports rather than fully qualified names in code.
- If adding multiple related fields, prefer grouping them into a record or small inner type when that fits local style.
- Extract duplicated logic when it is truly shared, but do not over-abstract simple or one-off code.
- Never revert unrelated local changes in a dirty worktree.
- Never use destructive git commands unless explicitly requested.
- Do not create commits unless explicitly requested.

## Forge chat titles

For new Codex chats in this repository or its linked worktrees, apply the following naming rule. Once the first concrete user task is clear, use the chat rename tool, if available, to rename the current chat once. Preserve any title the user supplied or set manually.

Build the title from these parts in order, joining the applicable parts with ` | `:

1. Add `RC` when the task is about Rogue Commander.
2. Add one task type:
   - `Bugfix` for fixing a bug.
   - `Content` for updating or changing content.
   - `Feature` for adding a feature.
   - `Improvement`, `Change`, or `Refactoring` when one of those better describes the task. Omit the type if none fits.
3. End with a short, specific description of the task or issue. If neither prefix applies, use the description alone.

Example: `RC | Bugfix | user decks loaded instead of rogue decks`

## Git branch naming

- The main branch is `master`.
- Use one topic branch per follow-up PR/MR; related changes can share a branch when they form one coherent review topic.
- Name new branches with one prefix followed by a short lowercase topic with hyphens:
  - `feature/<topic>` for new functionality on standalone Rogue Commander-descended branches, including features also intended for Forge.
  - `bugfix/<topic>` for fixes on standalone Rogue Commander-descended branches, including fixes also needed in Forge.
  - `rogue-follow-up/<topic>` for Forge-targeted integration branches, including remaining standalone changes and the Forge counterparts of shared fixes or features.
- Choose the prefix by the target and purpose of the work, not where the issue was discovered. Do not stack prefixes.
- Preserve existing long-lived branch names.

## Project layout (quick map)

- `forge-core`: core rules engine and shared game primitives.
- `forge-game`: gameplay flow, abilities, triggers, replacement/static systems.
- `forge-ai`: AI behavior and simulation logic.
- `forge-gui`: resources and shared GUI assets (including card scripts in `res/cardsfolder`).
- `forge-gui-desktop`: Swing desktop app and many tests.
- `forge-gui-mobile`, `forge-gui-mobile-dev`, `forge-gui-android`, `forge-gui-ios`: mobile stacks.

## Build, tests, and launch setup

- When builds or tests are authorized, consult the [build and testing guide](docs/Development/Build-and-Testing.md) for Maven commands, test scope, and test harness guidance.
- For IDE setup, launch configurations, and JVM flags, see the [IntelliJ setup guide](docs/Development/IntelliJ-setup/IntelliJ-setup.md).

## Code style and conventions

Follow existing file-local conventions first, then these defaults.

### Imports

- Use explicit `import` statements; do not use fully qualified class names inline.
- Keep imports at top, grouped by package style already used in the file.
- `checkstyle.xml` enforces at least:
  - no redundant imports
  - no unused imports

### Formatting

- Match surrounding file formatting exactly (legacy style varies by package).
- Keep line wrapping and brace style consistent with nearby code.
- Avoid reformat-only diffs unless requested.

### Types and APIs

- Prefer concrete domain types already used in the module over generic catch-all types.
- Use enums/records when existing code in that area already relies on them.
- Avoid introducing new abstraction layers unless necessary for repeated logic.
- Reuse existing utility methods before adding new helpers.
- Preserve existing collection and utility choices in the touched area (Guava, Forge utility types, etc.).

### Naming

- Use clear, direct names that describe behavior.
- Prefer action verbs for methods (`loadCard`, `handleMatchData`, `incrementNpcLevel`).
- Keep names consistent with neighboring classes and package patterns.

### Error handling

- Use guard clauses and early returns for invalid state checks.
- Catch narrow exceptions only when recovery/fallback is intentional.
- Do not swallow exceptions silently; either handle with context or propagate.
- Preserve existing nullability patterns in the touched area.

### Comments and docs

- Add comments only for non-obvious behavior or rule constraints.
- Prefer self-explanatory code over explanatory comments.
- Keep public API docs concise and aligned with established style.

## Rogue Commander-specific architecture rules

These are mandatory when touching Rogue Commander code.

- Keep effect logic inside the `RogueEffect` system.
- Keep NPC progression/dialog logic inside the `NPCEncounter` system.
- `RogueEffect` implementations should own their trigger-specific behavior (`onRunStart`, `onMatchStart`, `onMatchWin`, `onDefeat`, etc.).
- `NPCEncounter` implementations should own level-gated NPC logic and return `NPCContext` where appropriate.
- For Rogue effect-driven UI changes, location/helper classes should create the relevant context, dispatch through `RogueEffectComposite.INSTANCE`, then render from the modified context.
- Controllers should only:
  - persist raw run/match data
  - call composite trigger dispatchers
  - render/display resulting context/dialog objects
- Do not place effect-specific or NPC-specific logic directly in controllers.
- If an effect needs game data, persist that data generically on `RogueRun`, then let the effect read it itself.

## Broader architecture notes

- `forge-game` contains the ability system, triggers, replacement effects, static abilities, and zone/game flow logic.
- The ability system is centered on `AbilityFactory` and effect implementations under `forge-game/.../ability/effects/`.
- AI behavior is concentrated in `forge-ai`, especially `AiController`, `ComputerUtil*`, `SpellAbilityAi`, and `simulation/`.
- Card interactions are usually implemented through triggers, static abilities, replacement effects, and state-based handling rather than ad hoc controller logic.

## Card scripting

Before editing card scripts under `forge-gui/res/cardsfolder`, read the [card scripting conventions](docs/Card-scripting-API/Card-scripting-API.md#conventions). Use the same guide to find the syntax reference for the behavior you are changing.

## Platform and environment notes

- Before changing Android builds or packaging, read the [Android build guide](docs/Development/Android-Builds.md) and check the linked CI configuration. Verify Java API compatibility for code that ships on Android.
- Mobile platforms use LibGDX. Check existing mobile patterns before changing rendering or lifecycle behavior.
- Art assets added to the project should be copyright-free / public domain per repo guidance.

## Agent workflow recommendations

- Before editing, inspect nearby implementations in the same package.
- For Rogue UI changes, check patterns under `forge-gui-desktop/src/main/java/forge/screens/home/rogue/` first.
- Prefer minimal diffs that solve the exact requested problem.
- After edits, run only the narrowest verification command the user requested.
- When summarizing results, include touched file paths and any commands executed.
- When drafting commits, follow the conventions used by recent repository commits.
- For setup or IDE-specific troubleshooting, consult `CONTRIBUTING.md` and the documentation under `docs/Development/`.

## Additional local references

- `C:\Users\BEBENEDE\Documents\Mtg Rogue Contents_v2.0.0.pdf`
- `C:\Users\BEBENEDE\Documents\Mtg Rogue Rules_v2.0.0.pdf`

## Story and Lore Writing

When asked to write, rewrite, expand, or modify Rogue Commander story,
dialogue, lore, narrative text, NPC interactions, or flavor text:

1. Read `story/story.md` before writing.
2. Follow its general narrative and style rules.
3. If the task involves one or more named NPCs, read the corresponding
   NPC rubric file referenced by `story.md` before writing their dialogue.
4. When the current request primarily creates or revises creative text in
   repository files, use the `rogue-writing-lector` skill and complete its
   independent review workflow before responding.

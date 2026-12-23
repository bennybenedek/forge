# Merging upstream Forge into standalone Rogue Commander

Update local `master` from `origin-origin/master` as usual. Switch to
`rogueCommander_dev` with a clean working tree and index. From the repository
root, start the merge in PowerShell 7 or later.

```powershell
./tools/merge-upstream.ps1
```

The script uses local `master`. It never fetches, switches branches, stashes,
commits or pushes. It stops before merging if another Git operation is active
or an ignored local file overlaps an upstream path. Move any reported local
file to a safe location before retrying. Keep signing settings private.

## Review the merge

Git may report a modify/delete conflict that the script then resolves.
Use the final status to see what still needs attention.

```powershell
git status
git diff --cached --stat
git diff --name-only --diff-filter=U
```

The script keeps excluded paths absent, including new upstream files. It
leaves the merge open even when Git can merge everything cleanly. If local
`master` was already merged, there is nothing to commit.

- If Git detects a rename across an exclusion boundary, the script pauses
  before applying **any** exclusions. Review both names and preserve any
  needed content. Resolve excluded paths manually or abort the merge.
- Resolve remaining conflicts and review shared files even when Git merged
  them cleanly. Keep upstream fixes while removing obsolete module or
  packaging references. Keep the `forge-adventure` mobile UI launchers.
- Stage the intended resolutions, then run the check below. It reads the
  index, so unstaged corrections do not count.

```powershell
./tools/check-standalone.ps1
git diff --cached
```

If the check fails, correct the reported paths or build references, stage
the corrections and rerun the check. Once the result is satisfactory,
commit manually and promote to `rogueCommander` as usual. To cancel an open
merge, use `git merge --abort`. Save any new work you want to keep first.

## Maintaining exclusions

Edit [standalone-exclusions.txt](../../tools/standalone-exclusions.txt) in
the same change that removes the tracked files. Use one literal path from
the repository root per line, with forward slashes and a trailing slash
for a directory. Blank lines and lines beginning with `#` are ignored.
The merge uses the rules from the clean standalone checkout before merging.

Keep shared files such as `pom.xml` out of this list. When removing another
module, update the reference checks in [check-standalone.ps1](../../tools/check-standalone.ps1)
and the release archive checks as needed. Git ignore rules only cover
untracked files and cannot prevent additions from upstream.

## Adventure resources

The merge and index checks treat every directory under
`forge-gui/res/adventure/` except `common/` as a plane. New planes and
updates to excluded plane files are removed automatically. Keep exactly
one plane file, `Shandalar/forge-adventure.png`. On a fresh install the
mobile UI reads settings through `Config`, which needs a plane directory
even when starting Rogue. If upstream deletes or empties that image,
restore it and stage the correction before completing the merge.

The literal list excludes `common/decks/`, `common/music/` and seven
artwork source files. Keep the shared configuration, skins, sprites,
fonts and UI backgrounds. A move from a plane into `common/ui/`, for
example, needs manual review. Rogue decks in `res/rogue/` and playlists
in `res/music/` are separate from these exclusions.

## Release checks

Only the `rogueCommander` release job runs the automated exclusion checks.
It checks the repository and installer configuration before signing. Before
publication it inspects the desktop archive used by the installer JAR and
Windows MSI. The archive must contain both sets of launchers and `build.txt`
and must exclude Adventure Editor and the particle editor JAR.
Both the desktop archive and Android `assets.zip` must contain the
Shandalar image, shared configuration, skin, item atlas, building sprites
and both title backgrounds. Adventure files absent from the checked Git
index fail either archive check. Verify fresh installs as well as upgrades
because old resources can remain on disk after an update.

#Requires -Version 7.0
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
. "$PSScriptRoot/check-standalone.ps1"

function Test-ExcludedPath([string]$path) {
    if (Test-ExcludedPlanePath $path) { return $true }
    foreach ($rule in $rules) {
        if ($path -ceq $rule -or ($rule.EndsWith('/') -and $path.StartsWith($rule, [StringComparison]::Ordinal))) {
            return $true
        }
    }
    return $false
}

Push-Location "$PSScriptRoot/.."
try {
    if ((Invoke-StandaloneGit branch --show-current) -cne 'rogueCommander_dev') {
        throw 'Run this script on rogueCommander_dev.'
    }
    foreach ($marker in 'MERGE_HEAD', 'CHERRY_PICK_HEAD', 'REVERT_HEAD', 'rebase-apply', 'rebase-merge', 'sequencer', 'BISECT_START') {
        if (Test-Path -LiteralPath (Invoke-StandaloneGit rev-parse --git-path $marker)) {
            throw "Finish the current Git operation first ($marker)."
        }
    }
    if (Invoke-StandaloneGit status --porcelain --untracked-files=normal) {
        throw 'Start with a clean index and working tree, including untracked files.'
    }
    $before = Invoke-StandaloneGit rev-parse --verify HEAD
    $master = Invoke-StandaloneGit rev-parse --verify refs/heads/master
    Write-Host "Merging local master ($master) into rogueCommander_dev ($before)."
    $base = Invoke-StandaloneGit merge-base $before $master
    if ($base -eq $master) {
        Write-Host 'Already up to date.'
        return
    }
    Assert-StandaloneTree
    $rules = @(Get-StandaloneExclusions)

    # A three-way merge can overwrite ignored files even with --no-overwrite-ignore.
    $ignored = Invoke-StandaloneGit ls-files --others --ignored --exclude-standard -z
    if ($ignored) {
        $tree = Invoke-StandaloneGit ls-tree -rtz --name-only $master
        $incoming = [Collections.Generic.HashSet[string]]::new(
            ($tree -join "`n").Split([char]0), [StringComparer]::OrdinalIgnoreCase)
        foreach ($path in ($ignored -join "`n").Split([char]0)) {
            if ($path -and $incoming.Contains($path)) {
                throw "Local ignored path overlaps master: $path. Move it aside before merging."
            }
        }
    }

    # A move across the boundary could lose a retained file if handled as a deletion.
    $moves = Invoke-StandaloneGit diff --find-renames --diff-filter=R --name-status -z $base $master
    $crossings = @()
    if ($moves) {
        $fields = ($moves -join "`n").Split([char]0)
        for ($i = 0; $i + 2 -lt $fields.Count; $i += 3) {
            $from, $to = $fields[$i + 1], $fields[$i + 2]
            if ((Test-ExcludedPath $from) -ne (Test-ExcludedPath $to)) {
                $crossings += "$from -> $to"
            }
        }
    }

    git merge --no-ff --no-commit --no-autostash --no-overwrite-ignore master
    $exitCode = $LASTEXITCODE
    if ($exitCode -notin 0, 1 -or !(Test-Path -LiteralPath (Invoke-StandaloneGit rev-parse --git-path MERGE_HEAD)) -or
        (Invoke-StandaloneGit rev-parse HEAD) -ne $before -or (Invoke-StandaloneGit rev-parse MERGE_HEAD) -ne $master) {
        throw "Git did not start the expected merge (exit $exitCode). Inspect git status. No exclusions applied."
    }
    Write-Host 'Merge open for review. To cancel, run git merge --abort.'
    if ($crossings) {
        throw "Review renames before applying any exclusions manually:`n$($crossings -join "`n")"
    }
    foreach ($rule in $rules) {
        $paths = @(Invoke-StandaloneGit --literal-pathspecs ls-files --deduplicate -- $rule)
        if (!$paths.Count) { continue }
        Write-Host "Excluding $rule ($($paths.Count) paths)"
        # Preflight verified that none of these tracked paths existed on our side.
        # git rm also clears unmerged index entries left by modify/delete conflicts.
        Invoke-StandaloneGit --literal-pathspecs rm -r -q -f -- $rule
    }
    $planePaths = @(Get-ExcludedPlanePaths)
    if ($planePaths.Count) {
        Write-Host "Excluding Adventure plane content ($($planePaths.Count) paths)"
        # A new plane can exceed the Windows command line limit. Pass exact paths to Git.
        $pathFile = [IO.Path]::GetTempFileName()
        try {
            [IO.File]::WriteAllText($pathFile, ($planePaths -join [char]0))
            Invoke-StandaloneGit --literal-pathspecs rm -q -f --pathspec-from-file=$pathFile --pathspec-file-nul
        } finally {
            Remove-Item -LiteralPath $pathFile
        }
    }
    Assert-StandaloneTree
    Write-Host 'Review the staged changes and commit the merge manually.'
} finally {
    Pop-Location
}

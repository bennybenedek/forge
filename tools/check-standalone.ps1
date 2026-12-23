#Requires -Version 7.0
$ErrorActionPreference = 'Stop'

# Config needs a plane directory on first launch, even for the Rogue mobile UI.
$adventureRoot = 'forge-gui/res/adventure/'
$planeImage = "${adventureRoot}Shandalar/forge-adventure.png"

function Invoke-StandaloneGit {
    $result = git @args
    if ($LASTEXITCODE -ne 0) {
        throw "git $args failed (exit $LASTEXITCODE)."
    }
    $result
}

function Get-StandaloneExclusions {
    $rules = Invoke-StandaloneGit show ':tools/standalone-exclusions.txt'
    foreach ($line in $rules) {
        $path = $line.Trim()
        if (!$path -or $path.StartsWith('#')) { continue }
        if ($path -match '(^/|//|[\\:*?\[\]]|(^|/)(\.{1,2}|\.git)(/|$))') {
            throw "Invalid standalone exclusion: $path"
        }
        $path
    }
}

function Test-ExcludedPlanePath([string]$path) {
    if (!$path.StartsWith($adventureRoot, [StringComparison]::Ordinal)) { return $false }
    $relative = $path.Substring($adventureRoot.Length)
    return $relative.Contains('/') -and !$relative.StartsWith('common/', [StringComparison]::Ordinal) -and $path -cne $planeImage
}

function Get-ExcludedPlanePaths {
    $files = Invoke-StandaloneGit ls-files --deduplicate -z -- $adventureRoot
    foreach ($path in ($files -join "`n").Split([char]0)) {
        if (Test-ExcludedPlanePath $path) { $path }
    }
}

function Assert-StandaloneTree {
    $unmerged = Invoke-StandaloneGit diff --name-only --diff-filter=U
    if ($unmerged) {
        throw "Resolve and stage conflicts before checking standalone: $($unmerged -join ', ')"
    }
    $rules = @(Get-StandaloneExclusions)
    if (!$rules.Count) { throw 'The standalone exclusion list is empty.' }

    $violations = @(Invoke-StandaloneGit --literal-pathspecs ls-files -- @rules)
    $violations += @(Get-ExcludedPlanePaths)
    if (!(Invoke-StandaloneGit --literal-pathspecs ls-files -- $planeImage) -or
        [long](Invoke-StandaloneGit cat-file -s ":$planeImage") -eq 0) {
        $violations += "Missing or empty default plane image: $planeImage"
    }
    foreach ($path in 'pom.xml', 'forge-installer/pom.xml', 'forge-installer/libs/install.xml') {
        # Inspect the staged XML, including attributes in the installer filesets.
        [xml]$xml = (Invoke-StandaloneGit show ":$path") -join "`n"
        foreach ($node in $xml.SelectNodes('//@* | //text()')) {
            if ($node.Value -match 'adventure-editor|gdx-particle-editor|forge-lda|forge-gui-ios') {
                $violations += "$path references $($node.Value.Trim())"
            }
        }
    }
    if ($violations) {
        throw "Standalone exclusions violated:`n$($violations -join "`n")"
    }
    Write-Host 'Standalone exclusions and build references checked.'
}

# The merge script loads these functions before Git can change the working tree.
if ($MyInvocation.InvocationName -ne '.') {
    Push-Location "$PSScriptRoot/.."
    try {
        Assert-StandaloneTree
    } finally {
        Pop-Location
    }
}

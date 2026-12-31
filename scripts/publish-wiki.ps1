# scripts/publish-wiki.ps1
# Synchronizes the markdown documentation pages from the wiki/ directory
# to the repository's GitHub Wiki git clone (jakepanlilio2000/XDM-Enhanced.wiki.git).

[CmdletBinding()]
param(
    [switch]$DryRun
)

$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path "$PSScriptRoot\.."
$wikiSrcDir = Join-Path $repoRoot "wiki"
$appVersionJson = Join-Path $repoRoot "xdm-app\src\main\resources\app-version.json"
$wikiRepoUrl = "https://github.com/jakepanlilio2000/XDM-Enhanced.wiki.git"
$tempWikiDir = Join-Path $env:TEMP "XDM-Enhanced-wiki-deploy"

Write-Host "==> XDM Enhanced Wiki Sync Tool <==" -ForegroundColor Cyan
if ($DryRun) {
    Write-Host "[MODE: DRY-RUN ONLY - No remote commits or pushes will be executed]" -ForegroundColor Yellow
}

if (-not (Test-Path $wikiSrcDir)) {
    Write-Error "Source wiki directory not found at $wikiSrcDir"
    exit 1
}

if (-not (Test-Path $appVersionJson)) {
    Write-Error "app-version.json not found at $appVersionJson"
    exit 1
}
$currentVersion = (Get-Content $appVersionJson -Raw | ConvertFrom-Json).currentVersion
if ([string]::IsNullOrWhiteSpace($currentVersion)) {
    Write-Error "Could not read currentVersion from $appVersionJson"
    exit 1
}

$pageFiles = @(Get-ChildItem "$wikiSrcDir\*.md" -File)
$sourceNames = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
foreach ($f in $pageFiles) { [void]$sourceNames.Add($f.Name) }
Write-Host "Found $($pageFiles.Count) markdown pages in $wikiSrcDir (app v$currentVersion)" -ForegroundColor Green

if (Test-Path $tempWikiDir) {
    Write-Host "Cleaning existing temporary clone directory..."
    Remove-Item -Recurse -Force $tempWikiDir
}

try {
    Write-Host "Checking out remote wiki repository from $wikiRepoUrl..."
    $prevEap = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    try {
        # Ensure gh credentials helper is active if available
        if (Get-Command gh -ErrorAction SilentlyContinue) {
            & gh auth setup-git 2>$null
        }
        & git clone $wikiRepoUrl $tempWikiDir
        $cloneExit = $LASTEXITCODE
    } finally {
        $ErrorActionPreference = $prevEap
    }
    if ($cloneExit -ne 0) {
        Write-Host "Clone failed (exit $cloneExit). Please ensure the GitHub Wiki has been initialized once via github.com/jakepanlilio2000/XDM-Enhanced/wiki by clicking 'Create the first page'." -ForegroundColor Yellow
        exit 1
    }

    Write-Host "Copying $($pageFiles.Count) pages into wiki repository..."
    Copy-Item "$wikiSrcDir\*.md" $tempWikiDir -Force

    # Prune markdown files removed from wiki/
    $existingPages = @(Get-ChildItem "$tempWikiDir\*.md" -File)
    $prunedCount = 0
    foreach ($existing in $existingPages) {
        if (-not $sourceNames.Contains($existing.Name)) {
            Write-Host "Removing deleted page: $($existing.Name)" -ForegroundColor Yellow
            Remove-Item -Force $existing.FullName
            $prunedCount++
        }
    }
    if ($prunedCount -gt 0) {
        Write-Host "Pruned $prunedCount deleted markdown page(s)." -ForegroundColor Yellow
    }

    Push-Location $tempWikiDir
    try {
        $prevEap = $ErrorActionPreference
        $ErrorActionPreference = "Continue"
        try {
            & git add -A
            if ($LASTEXITCODE -ne 0) { throw "git add failed with exit code $LASTEXITCODE" }
            $status = & git status --porcelain
            if ($LASTEXITCODE -ne 0) { throw "git status failed with exit code $LASTEXITCODE" }
        } finally {
            $ErrorActionPreference = $prevEap
        }

        if ($status) {
            Write-Host "Pending changes to sync:" -ForegroundColor Yellow
            $prevEap = $ErrorActionPreference
            $ErrorActionPreference = "Continue"
            try {
                & git status --short
                & git diff --stat HEAD
                if ($DryRun) {
                    Write-Host "[DRY RUN] Dry run complete. No commit or push was executed." -ForegroundColor Yellow
                } else {
                    $commitMsg = "docs(wiki): synchronize $($pageFiles.Count) user and developer guide pages with v$currentVersion"
                    & git commit -s -m $commitMsg
                    if ($LASTEXITCODE -ne 0) { throw "git commit failed with exit code $LASTEXITCODE" }
                    & git push origin master
                    if ($LASTEXITCODE -ne 0) { throw "git push failed with exit code $LASTEXITCODE" }
                    Write-Host "Wiki pages successfully synchronized and published!" -ForegroundColor Green
                }
            } finally {
                $ErrorActionPreference = $prevEap
            }
        } else {
            Write-Host "Wiki is already up-to-date. No changes to commit." -ForegroundColor Cyan
        }
    } finally {
        Pop-Location
    }
} finally {
    if (Test-Path $tempWikiDir) {
        Remove-Item -Recurse -Force $tempWikiDir -ErrorAction SilentlyContinue
    }
}

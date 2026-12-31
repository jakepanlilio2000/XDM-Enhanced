param(
    [string]$TargetDir = "",
    [string]$Action = "check",
    [int]$PidToWait = 0,
    [int]$TimeoutSec = 6
)

$appName = "xdm-app.exe"

function Normalize-FullPath {
    param([string]$Path)
    if ([string]::IsNullOrWhiteSpace($Path)) { return "" }
    return [IO.Path]::GetFullPath($Path).TrimEnd('\', '/').ToLowerInvariant()
}

function Get-TargetXdmProcess {
    param([string]$Dir)
    if ([string]::IsNullOrWhiteSpace($Dir) -eq $false) {
        $dirs = @($Dir)
    } else {
        $dirs = @("$env:LOCALAPPDATA\Programs\XDM Enhanced", "$env:ProgramFiles\XDM Enhanced")
    }
    $targets = @($dirs | ForEach-Object { Normalize-FullPath (Join-Path $_ $appName) })

    $procs = @(Get-CimInstance Win32_Process -Filter "Name = '$appName'" -ErrorAction SilentlyContinue | Where-Object {
        $_.ExecutablePath -and ($targets -contains (Normalize-FullPath $_.ExecutablePath))
    })
    return $procs
}

if ($Action -eq "check") {
    $procs = @(Get-TargetXdmProcess -Dir $TargetDir)
    if ($procs.Count -gt 0) {
        [Console]::Out.Write("RUNNING:$($procs[0].ProcessId)")
    } else {
        [Console]::Out.Write("NOT_RUNNING")
    }
    exit 0
}

if ($Action -eq "shutdown") {
    $pidsToMonitor = [System.Collections.Generic.List[int]]::new()
    if ($PidToWait -gt 0 -and (Get-Process -Id $PidToWait -ErrorAction SilentlyContinue)) {
        $pidsToMonitor.Add($PidToWait)
    }
    if ($PidToWait -le 0 -or [string]::IsNullOrWhiteSpace($TargetDir) -eq $false) {
        foreach ($p in @(Get-TargetXdmProcess -Dir $TargetDir)) {
            if (-not $pidsToMonitor.Contains([int]$p.ProcessId)) {
                $pidsToMonitor.Add([int]$p.ProcessId)
            }
        }
    }

    if ($pidsToMonitor.Count -eq 0) {
        [Console]::Out.Write("CLOSED")
        exit 0
    }

    # 1. Request graceful shutdown via loopback HTTP IPC
    try {
        Invoke-RestMethod -Uri "http://127.0.0.1:8597/shutdown" -Method Post -TimeoutSec 2 -ErrorAction SilentlyContinue | Out-Null
    } catch {}

    # 2. Invoke --shutdown argument via executable
    if ($TargetDir -and (Test-Path (Join-Path $TargetDir $appName))) {
        try {
            Start-Process -FilePath (Join-Path $TargetDir $appName) -ArgumentList "--shutdown" -ErrorAction SilentlyContinue | Out-Null
        } catch {}
    }

    # 3. Bounded wait for all target processes to terminate cleanly
    $deadline = [System.DateTime]::UtcNow.AddSeconds($TimeoutSec)
    while ([System.DateTime]::UtcNow -lt $deadline) {
        Start-Sleep -Milliseconds 400
        $alive = @($pidsToMonitor | Where-Object { Get-Process -Id $_ -ErrorAction SilentlyContinue })
        if ($alive.Count -eq 0) {
            [Console]::Out.Write("CLOSED")
            exit 0
        }
    }
    $stillAlive = @($pidsToMonitor | Where-Object { Get-Process -Id $_ -ErrorAction SilentlyContinue })
    if ($stillAlive.Count -eq 0) {
        [Console]::Out.Write("CLOSED")
    } else {
        [Console]::Out.Write("STILL_RUNNING:$($stillAlive[0])")
    }
    exit 0
}

if ($Action -eq "force") {
    $pidsToKill = [System.Collections.Generic.List[int]]::new()
    if ($PidToWait -gt 0 -and (Get-Process -Id $PidToWait -ErrorAction SilentlyContinue)) {
        $pidsToKill.Add($PidToWait)
    }
    if ($PidToWait -le 0 -or [string]::IsNullOrWhiteSpace($TargetDir) -eq $false) {
        foreach ($p in @(Get-TargetXdmProcess -Dir $TargetDir)) {
            if (-not $pidsToKill.Contains([int]$p.ProcessId)) {
                $pidsToKill.Add([int]$p.ProcessId)
            }
        }
    }
    if ($pidsToKill.Count -gt 0) {
        foreach ($procId in $pidsToKill) {
            Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
        }
        Start-Sleep -Milliseconds 500
    }
    [Console]::Out.Write("TERMINATED")
    exit 0
}

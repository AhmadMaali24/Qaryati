$ErrorActionPreference = 'Stop'
$envFile = Join-Path $PSScriptRoot '.env'
if (Test-Path -LiteralPath $envFile) {
    Write-Output 'docker/.env already exists. Using the existing credentials.'
    return
}

function New-LocalPassword {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($bytes)
        return [BitConverter]::ToString($bytes).Replace('-', '')
    } finally {
        $rng.Dispose()
    }
}

$content = "QARYATI_COMPOSE_DB_PASSWORD=$(New-LocalPassword)`nQARYATI_COMPOSE_ROOT_PASSWORD=$(New-LocalPassword)`n"
$bytesToWrite = [Text.Encoding]::ASCII.GetBytes($content)
$file = [IO.File]::Open($envFile, [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
try {
    $file.Write($bytesToWrite, 0, $bytesToWrite.Length)
} finally {
    $file.Dispose()
}
Write-Output 'Created docker/.env with local development credentials.'

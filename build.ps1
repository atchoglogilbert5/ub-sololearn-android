param(
    [Parameter(Mandatory = $true)][string]$PlatformJar,
    [Parameter(Mandatory = $true)][string]$BuildTools,
    [Parameter(Mandatory = $true)][string]$OutputApk,
    [string]$ClientId = '',
    [Parameter(Mandatory = $true)][string]$KeyStore
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
# Keep the password out of command-line arguments and public source.
$env:UB_SIGN_PASSWORD = if ($env:UB_KEYSTORE_PASSWORD) { $env:UB_KEYSTORE_PASSWORD } else { 'changeit' }
$javaHomeProperty = java -XshowSettings:properties -version 2>&1 |
    Select-String 'java\.home\s*=\s*(.+)' | Select-Object -First 1
$env:JAVA_HOME = $javaHomeProperty.Matches[0].Groups[1].Value.Trim()
$jdk = Join-Path $env:JAVA_HOME 'bin'
# OAuth client IDs are public identifiers, not client secrets.
if ([string]::IsNullOrWhiteSpace($ClientId)) {
    $ClientId = 'Ov23lilf9zFUSuRPYVj4'
}
if ($ClientId -cnotmatch '^[A-Za-z0-9_]{10,100}
    throw 'ClientId must be a public GitHub OAuth Client ID.'
}
$platform = (Resolve-Path -LiteralPath $PlatformJar).Path
$tools = (Resolve-Path -LiteralPath $BuildTools).Path
$output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputApk)
$signingKey = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($KeyStore)
$build = Join-Path $PSScriptRoot 'build'
$classes = Join-Path $build 'classes'
New-Item -ItemType Directory -Force $build, $classes | Out-Null
$manifest = Join-Path $PSScriptRoot 'AndroidManifest.xml'
$config = Join-Path $build 'AppConfig.java'
'package com.ub.sololearn; final class AppConfig { static final String CLIENT_ID = "' + $ClientId + '"; }' |
    Set-Content -LiteralPath $config -Encoding ascii
$sources = @(Get-ChildItem (Join-Path $PSScriptRoot 'src') -Filter '*.java' |
    Select-Object -ExpandProperty FullName)
& (Join-Path $jdk 'javac.exe') -encoding UTF-8 --release 8 -classpath $platform -d $classes @sources $config
$classJar = Join-Path $build 'classes.jar'
& (Join-Path $jdk 'jar.exe') cf $classJar -C $classes .
& (Join-Path $tools 'd8.bat') --lib $platform --min-api 26 --output $build $classJar

$unsigned = Join-Path $build 'unsigned.apk'
$aligned = Join-Path $build 'aligned.apk'
$res = Join-Path $PSScriptRoot 'res'
$compiled = Join-Path $build 'resources.zip'
& (Join-Path $tools 'aapt2.exe') compile --dir $res -o $compiled
& (Join-Path $tools 'aapt2.exe') link -I $platform --manifest $manifest --version-code 41 --version-name '0.4.21' -o $unsigned $compiled
& (Join-Path $jdk 'jar.exe') uf $unsigned -C $build classes.dex
& (Join-Path $tools 'zipalign.exe') -f -p 4 $unsigned $aligned
if (-not (Test-Path -LiteralPath $signingKey -PathType Leaf)) {
    throw 'Signing key missing. Generate or recover a permanent signing key before building.'
}
try {
    & (Join-Path $tools 'apksigner.bat') sign --ks $signingKey --ks-key-alias ub-sololearn --ks-pass env:UB_SIGN_PASSWORD --key-pass env:UB_SIGN_PASSWORD --v4-signing-enabled false --out $output $aligned
    & (Join-Path $tools 'apksigner.bat') verify --verbose --print-certs $output
} finally {
    Remove-Item Env:UB_SIGN_PASSWORD -ErrorAction SilentlyContinue
}
) {
    throw 'ClientId must be a public GitHub OAuth Client ID.'
}
$platform = (Resolve-Path -LiteralPath $PlatformJar).Path
$tools = (Resolve-Path -LiteralPath $BuildTools).Path
$output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputApk)
$signingKey = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($KeyStore)
$build = Join-Path $PSScriptRoot 'build'
$classes = Join-Path $build 'classes'
New-Item -ItemType Directory -Force $build, $classes | Out-Null
$manifest = Join-Path $PSScriptRoot 'AndroidManifest.xml'
$config = Join-Path $build 'AppConfig.java'
'package com.ub.sololearn; final class AppConfig { static final String CLIENT_ID = "' + $ClientId + '"; }' |
    Set-Content -LiteralPath $config -Encoding ascii
$sources = @(Get-ChildItem (Join-Path $PSScriptRoot 'src') -Filter '*.java' |
    Select-Object -ExpandProperty FullName)
& (Join-Path $jdk 'javac.exe') -encoding UTF-8 --release 8 -classpath $platform -d $classes @sources $config
$classJar = Join-Path $build 'classes.jar'
& (Join-Path $jdk 'jar.exe') cf $classJar -C $classes .
& (Join-Path $tools 'd8.bat') --lib $platform --min-api 26 --output $build $classJar

$unsigned = Join-Path $build 'unsigned.apk'
$aligned = Join-Path $build 'aligned.apk'
$res = Join-Path $PSScriptRoot 'res'
$compiled = Join-Path $build 'resources.zip'
& (Join-Path $tools 'aapt2.exe') compile --dir $res -o $compiled
& (Join-Path $tools 'aapt2.exe') link -I $platform --manifest $manifest --version-code 40 --version-name '0.4.20' -o $unsigned $compiled
& (Join-Path $jdk 'jar.exe') uf $unsigned -C $build classes.dex
& (Join-Path $tools 'zipalign.exe') -f -p 4 $unsigned $aligned
if (-not (Test-Path -LiteralPath $signingKey -PathType Leaf)) {
    throw 'Signing key missing. Generate or recover a permanent signing key before building.'
}
try {
    & (Join-Path $tools 'apksigner.bat') sign --ks $signingKey --ks-key-alias ub-sololearn --ks-pass env:UB_SIGN_PASSWORD --key-pass env:UB_SIGN_PASSWORD --v4-signing-enabled false --out $output $aligned
    & (Join-Path $tools 'apksigner.bat') verify --verbose --print-certs $output
} finally {
    Remove-Item Env:UB_SIGN_PASSWORD -ErrorAction SilentlyContinue
}

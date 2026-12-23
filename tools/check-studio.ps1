param([Parameter(Mandatory=$true)][string]$Studio,
      [string]$Aar = "$PSScriptRoot/../library/build/outputs/aar/library-release.aar")
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path "$PSScriptRoot/..").Path
$ide = (Resolve-Path $Studio).Path.Replace('\','/')
$out = "$root/.tmp/studio-tests"
[void](New-Item -ItemType Directory -Force -Path $out)
$cp = "$ide/lib/*;$ide/plugins/android/lib/*;$ide/plugins/java/lib/*;$out"
& "$ide/jbr/bin/javac.exe" -encoding UTF-8 -proc:none -cp $cp -d $out "$PSScriptRoot/StudioCheck.java"
if ($LASTEXITCODE) { throw 'Cannot compile StudioCheck' }
& "$ide/jbr/bin/java.exe" -cp $cp StudioCheck $Aar
if ($LASTEXITCODE) { throw 'AAR attribute lookup failed' }

& "$root/studio-plugin/build.ps1" -Studio $ide
$cache = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { "$HOME/.gradle" }
$ham = Get-ChildItem "$cache/caches/modules-2/files-2.1/org.hamcrest/hamcrest-core" -Recurse -Filter 'hamcrest-core-1.3.jar' | Select-Object -First 1
if (!$ham) { throw 'Run the sample unit tests first' }
$cp = "$ide/lib/*;$out;$($ham.FullName);$root/studio-plugin/build/background-kit-completion.jar"
& "$ide/jbr/bin/javac.exe" -encoding UTF-8 -proc:none -cp $cp -d $out "$root/studio-plugin/test/EditorTest.java"
if ($LASTEXITCODE) { throw 'Cannot compile editor tests' }
$vm = (Get-Content "$ide/product-info.json" -Raw | ConvertFrom-Json).launch[0].additionalJvmArguments |
    Where-Object { $_ -match '^--add-opens|^-Djna|^-Xboot|^-Djava.system' } |
    ForEach-Object { $_.Replace('%IDE_HOME%', $ide) }
& "$ide/jbr/bin/java.exe" @vm "-Didea.home.path=$ide" "-Didea.config.path=$out/config" `
    "-Didea.plugins.path=$out/plugins" "-Didea.system.path=$out/system" "-Didea.log.path=$out/log" `
    "-Djava.awt.headless=true" "-Didea.platform.prefix=AndroidStudio" "-Didea.is.unit.test=true" `
    -cp $cp junit.textui.TestRunner EditorTest
if ($LASTEXITCODE) { throw 'XML editor test failed' }

param([Parameter(Mandatory=$true)][string]$Studio)
$ErrorActionPreference = 'Stop'
$out = Join-Path $PSScriptRoot 'build/classes'
[void](New-Item -ItemType Directory -Force -Path $out)
[xml]$schema = Get-Content -Raw -Encoding UTF8 (Join-Path $PSScriptRoot '../library/src/main/res/values/attrs.xml')
[IO.File]::WriteAllLines((Join-Path $out 'background-kit-attributes.txt'),
    [string[]]$schema.resources.'declare-styleable'.attr.name, [Text.UTF8Encoding]::new($false))
& "$Studio/jbr/bin/javac.exe" -proc:none -encoding UTF-8 --release 21 -cp "$Studio/lib/*" -d $out "$PSScriptRoot/src/dev/backgroundkit/BlCompletion.java"
if ($LASTEXITCODE) { throw 'Plugin compilation failed' }
& "$Studio/jbr/bin/jar.exe" --create --file "$PSScriptRoot/build/background-kit-completion.jar" -C $out . -C "$PSScriptRoot/resources" .
if ($LASTEXITCODE) { throw 'Plugin packaging failed' }

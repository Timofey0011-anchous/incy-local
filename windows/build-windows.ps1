param([switch]$SetupOnly)
$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try{
 $asm="../.cache/asm-9.9.jar;../.cache/asm-tree-9.9.jar"
 $dest=Join-Path $PSScriptRoot 'build'
 if(Test-Path -LiteralPath $dest){
   if((Resolve-Path $dest).Path -ne $dest){throw 'Unexpected build path'}
   Remove-Item -Recurse -Force -LiteralPath $dest
 }
 New-Item -ItemType Directory -Force build/patch,build/ext,build/test|Out-Null
 . ../pin.ps1
 New-LocalPinSource windows
 Copy-Item config/* pkg/incy/config -Force -Recurse
 Copy-Item ../shared/*.dat pkg/incy/config/data/geo_profiles/bcf6c8
 Copy-Item incy.cfg pkg/incy/app -Force
 $app="pkg/incy/app"
 $jar="$app/incy-desktop-3.9.13.jar"
 $out=(Resolve-Path ../outputs).Path
 javac -encoding UTF-8 -cp $asm -d build/patch Patch.java Managed.java PrivateMenus.java Actions.java
 if($LASTEXITCODE){throw 'ASM compiler'}
 java -cp "build/patch;$asm;$app/*" Patch base.jar build/client.jar
 if($LASTEXITCODE){throw 'patch'}
 javac --release 21 -encoding UTF-8 -Xlint:deprecation,unchecked -cp "build/client.jar;$app/*" -d build/ext build/Extra.java Daily.java
 if($LASTEXITCODE){throw 'client'}
 jar uf build/client.jar -C build/ext .
 if($LASTEXITCODE){throw 'bundle'}
 javac --release 21 -encoding UTF-8 -cp "build/client.jar;$app/*" -d build/test Test.java DailyTest.java
 if($LASTEXITCODE){throw 'tests'}
 foreach($name in 'DailyTest','Test'){
   java -ea -Xverify:all -cp "build/test;build/client.jar;$app/*" "local.$name"
   if($LASTEXITCODE){throw $name}
 }
 java -cp "build/patch;$asm" Actions build/client.jar
 if($LASTEXITCODE){throw "menus"}
 Copy-Item build/client.jar $jar
 $hash=(Get-FileHash $jar).Hash
 (Get-Content Setup.template -Raw).Replace('NEWHASH',$hash)|Set-Content "$dest\InstallerFinal.cs"
 $zip="$dest\INCY-Local-Windows-Final-x64.zip"
 $exe="$dest\INCY-Local-Setup-Final-x64.exe"
 Push-Location pkg/incy
 try{
  7z a -tzip -mx=5 "$zip" ".\*"|Select-Object -Last 3
  if($LASTEXITCODE){throw 'setup payload'}
 }finally{Pop-Location}
 & "$env:WINDIR/Microsoft.NET/Framework64/v4.0.30319/csc.exe" /nologo /target:winexe /platform:x64 /codepage:65001 /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll /r:Microsoft.CSharp.dll "/resource:$zip,payload.zip" "/out:$exe" "$dest\InstallerFinal.cs"
 if($LASTEXITCODE){throw 'setup'}
 New-Item -ItemType Directory -Force build/clean,build/upgrade|Out-Null
 $previous=if($env:INCY_PREVIOUS_ZIP){$env:INCY_PREVIOUS_ZIP}else{Write-Host "No previous ZIP, checking reinstall";$zip}
 7z x -y -obuild/upgrade/setup-test $previous|Select-Object -Last 2
 if($LASTEXITCODE){throw 'previous build'}
 $pref='build/upgrade/setup-test/config/preferences.json'
 Add-Content -LiteralPath $pref -Value ' '
 $before=(Get-FileHash $pref).Hash
 foreach($dir in 'build/clean','build/upgrade'){
   $proc=Start-Process -WorkingDirectory (Resolve-Path $dir) -FilePath $exe -ArgumentList "/test" -WindowStyle Hidden -PassThru -Wait
   if($proc.ExitCode -or (Get-FileHash "$dir/setup-test/app/incy-desktop-3.9.13.jar").Hash -ne $hash){throw $dir}
   foreach($file in 'incy.exe','app/incy.cfg','app/resources/bin/incy-worker.exe','app/resources/bin/incycore.dll'){
     if((Get-FileHash "$dir/setup-test/$file").Hash -ne (Get-FileHash "pkg/incy/$file").Hash){throw "$dir mismatch: $file"}
   }
   Write-Output "$dir OK"
 }
 if($before -ne (Get-FileHash $pref).Hash){throw 'settings overwritten'}
 Copy-Item $exe $out
 if($SetupOnly){Remove-Item -LiteralPath $zip}else{Copy-Item $zip $out}
}finally{Remove-Item Env:INCY_TEST_PIN -ErrorAction SilentlyContinue;Pop-Location}

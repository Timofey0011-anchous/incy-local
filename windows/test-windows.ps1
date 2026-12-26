$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try{
 foreach($day in '86400000','1500'){
  $dir=Join-Path $PSScriptRoot "build\probe-$day"
  if(Test-Path -LiteralPath $dir){
   if((Resolve-Path $dir).Path -ne $dir){throw 'Unexpected probe path'}
   Remove-Item -Recurse -Force -LiteralPath $dir
  }
  New-Item -ItemType Directory -Force "$dir/classes"|Out-Null
  Copy-Item build/clean/setup-test "$dir/isolated" -Recurse
  $client="$dir/isolated"
  $app="$client/app"
  $cfg="$app/incy.cfg"
  (Get-Content $cfg -Raw).Replace('app.mainclass=llc.itdev.incy.MainKt',('app.mainclass=local.Probe'+[Environment]::NewLine+'app.classpath=$APPDIR\probe.jar'))+[Environment]::NewLine+'java-options=-ea'+[Environment]::NewLine+'java-options=-Xverify:all'|Set-Content $cfg
  $sources=@('NetworkTest.java','GeoTest.java','Probe.java','DailyTest.java','Test.java')
  if($day -ne '86400000'){
    (Get-Content Daily.java -Raw).Replace('86_400_000L','1500L')|Set-Content "$dir/Daily.java"
    $sources+="$dir/Daily.java"
  }
  javac --release 21 -encoding UTF-8 -cp "$app/*" -d "$dir/classes" @sources
  if($LASTEXITCODE){throw 'probe'}
  if($day -ne '86400000'){
    jar uf "$app/incy-desktop-3.9.12.jar" -C "$dir/classes" local/Daily.class
    if($LASTEXITCODE){throw 'test variant'}
  }
  jar cf "$app/probe.jar" -C "$dir/classes" local
  if($LASTEXITCODE){throw 'test jar'}
  $p=Start-Process -FilePath "$client/incy.exe" -WorkingDirectory $client -WindowStyle Hidden -PassThru
  if(!$p.WaitForExit(60000)){$p.Kill();throw 'probe timeout'}
  $log=Get-Content "$client/probe.txt"
  $log|Select-String 'Daily test OK|integrity OK|retention OK|verified|Auto requests|Exception|Error'
  if($p.ExitCode -or $log -match 'AssertionError|Exception in thread' -or ($log -match 'geo integrity OK').Count -ne 2){throw 'Geo checks'}
  if($day -eq '86400000' -and ($log -match 'name order/retention OK').Count -ne 4){throw 'subscription checks'}
  if($day -eq '1500' -and !($log -match 'Auto requests incl import 2 rows 1')){throw 'time check'}
 }
}finally{Pop-Location}

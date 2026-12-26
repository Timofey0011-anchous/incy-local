param([Parameter(Mandatory=$true)][string]$Serial)
$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try{
 function Invoke-Device { & "$env:ANDROID_HOME/platform-tools/adb.exe" -s $Serial @args; if($LASTEXITCODE){throw 'adb'} }
 $id='llc.itdev.incy.personal'
 $apk=(Invoke-Device shell pm path $id).Substring(8).Trim()
 if(!$apk.StartsWith('/data/app/')){throw 'Install the release first'}
 $sdk="$env:ANDROID_HOME/platforms/android-37.0/android.jar"
 foreach($day in '86400000','500'){
   $dir="$pwd/build/test-$day"
   New-Item -ItemType Directory -Force "$dir/classes"|Out-Null
   $sources=@('DroidTest.java','PanelTest.java','NamesTest.java')
   if($day -eq '500'){
     (Get-Content Daily.java -Raw).Replace('DAY=86400000L','DAY=500L')|Set-Content "$dir/Daily.java"
     $sources+="$dir/Daily.java"
   }
   javac --release 8 -Xlint:deprecation,-options -encoding UTF-8 -cp "$sdk;build/android/classes" -d "$dir/classes" @sources
   if($LASTEXITCODE){throw 'test classes'}
   jar cf "$dir/check.jar" -C "$dir/classes" .
   & "$env:ANDROID_HOME/build-tools/37.0.0/d8.bat" --min-api 24 --lib "$sdk" --classpath build/android/patch.jar --output "$dir/check.zip" "$dir/check.jar"
   if($LASTEXITCODE){throw 'dex'}
   $path="/data/local/tmp/incy-final-$day.zip"
   Invoke-Device push "$dir/check.zip" $path
   try{
     Invoke-Device shell chmod 444 $path
     $tests=@("DroidTest $day")
     if($day -eq '86400000'){$tests+=@("local.inspector.PanelTest","NamesTest")}
     foreach($case in $tests){Invoke-Device shell "CLASSPATH=$($path):$apk app_process /system/bin $case"}
   }finally{Invoke-Device shell unlink $path}
 }
}finally{Pop-Location}

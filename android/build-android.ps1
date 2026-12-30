$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try {
 $env:JDK_JAVA_OPTIONS='--enable-native-access=ALL-UNNAMED'
 $bt="$env:ANDROID_HOME/build-tools/37.0.0"
 $jar="$env:ANDROID_HOME/platforms/android-37.0/android.jar"
 $build=Join-Path $PSScriptRoot 'build/android'
 if(Test-Path -LiteralPath $build){
   if((Resolve-Path $build).Path -ne (Join-Path $PSScriptRoot 'build\android')){throw 'Unexpected build path'}
   Remove-Item -Recurse -Force -LiteralPath $build
 }
 New-Item -ItemType Directory -Force "$build/classes","$build/dex"|Out-Null
 . ../pin.ps1
 New-LocalPinSource android
 Copy-Item overlay/* inc -Recurse -Force
 Copy-Item ../shared/*.dat inc/assets/defaults
 javac --release 8 -Xlint:deprecation,-options -encoding UTF-8 -cp $jar -d "$build/classes" Schema.java build/android/Panel.java Defaults.java Daily.java
 if($LASTEXITCODE){throw 'Java'}
 jar cf "$build/patch.jar" -C "$build/classes" .
 if($LASTEXITCODE){throw 'JAR'}
 & "$bt/d8.bat" --min-api 24 --lib $jar --output "$build/dex" "$build/patch.jar"
 if($LASTEXITCODE){throw 'D8'}
 java -jar ../.cache/apktool.jar b inc -f -p fw -o "$build/unsigned.apk"
 if($LASTEXITCODE){throw 'apktool'}
 $zip=[IO.Compression.ZipFile]::Open("$build/unsigned.apk",'Update')
 try{
   if($zip.GetEntry('classes4.dex')){throw 'Unexpected fourth DEX'}
   [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,"$build/dex/classes.dex",'classes4.dex')|Out-Null
 }finally{$zip.Dispose()}
 . ./signing.ps1
 try {Sign-PersonalBuild "$build/unsigned.apk" "$pwd/build/final.apk"}
 finally {Remove-Item Env:INCY_MOD_PASS -ErrorAction SilentlyContinue}
 ./verify.ps1
 Copy-Item build/final.apk ../outputs/INCY-Local-4.0.9-Final.apk
}finally{Pop-Location}

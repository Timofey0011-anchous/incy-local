#requires -Version 7.4
param([ValidateSet('android','windows','all')]$Platform='all')
$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try {
 New-Item -ItemType Directory -Force .cache,outputs | Out-Null
 function Get-VerifiedInput($name,$url,$sha){
    $path=".cache/$name"
    if(!(Test-Path -LiteralPath $path)){
      Invoke-WebRequest $url -OutFile "$path.partial"
      if((Get-FileHash "$path.partial").Hash -ne $sha){throw "Checksum mismatch: $name"}
      Move-Item -LiteralPath "$path.partial" -Destination $path
    }
    if((Get-FileHash $path).Hash -ne $sha){throw "Checksum mismatch: $name"}
 }
 $release='https://github.com/INCY-DEV/incy-platforms/releases/download'
 if($Platform -ne 'android'){
   Get-VerifiedInput win.zip "$release/desktop-v3.9.12/incy-windows-portable.zip" DE0515C330459CE791E0E2B0AAE92F608192DDE6E4C570EDDA244C777F3CB23D
   $maven='https://repo.maven.apache.org/maven2'
   Get-VerifiedInput asm-9.9.jar "$maven/org/ow2/asm/asm/9.9/asm-9.9.jar" 03D99A74AD1EE5C71334EF67437F4EF4FE3488CAA7C96D8645ABC73C8E2017D4
   Get-VerifiedInput asm-tree-9.9.jar "$maven/org/ow2/asm/asm-tree/9.9/asm-tree-9.9.jar" 42178F3775C9C63F9E5E1446747D29B4ECA4D91BD6E75E5C43CFA372A47D38C6
   Get-VerifiedInput zxing-core.jar "$maven/com/google/zxing/core/3.5.4/core-3.5.4.jar" 71DE5D89341B5FCF5DD89DA7F44E84D825D0E084CDF3EC77C9ABE26B0F0CEB13
   if(Test-Path windows/pkg){throw 'Use a clean checkout or move the generated windows/pkg directory first'}
   [IO.Compression.ZipFile]::ExtractToDirectory("$PWD/.cache/win.zip","$PWD/windows/pkg")
   Copy-Item windows/pkg/incy/app/incy-desktop-3.9.12.jar windows/base.jar
   Copy-Item windows/incy.cfg,.cache/zxing-core.jar windows/pkg/incy/app -Force
   Copy-Item windows/LICENSE-ZXing.txt windows/pkg/incy
   Copy-Item windows/config/* windows/pkg/incy/config -Recurse -Force
   $geo='windows/pkg/incy/config/data/geo_profiles/bcf6c8'
   New-Item -ItemType Directory -Force $geo|Out-Null
   Copy-Item shared/*.dat $geo
 }
 if($Platform -ne 'windows'){
   Get-VerifiedInput Incy.apk "$release/android-v4.0.9/Incy.apk" 52A409848771610568360F2F818D0A8AAB4225373F1E1C3253CCB3BA220E93F6
   Get-VerifiedInput apktool.jar 'https://github.com/iBotPeaches/Apktool/releases/download/v3.0.3/apktool_3.0.3.jar' DBF930B076C6B9BE08D57C449CACEFC3BDD6B71EBD59B3066FC0E1F5B14F9423
   if(Test-Path android/inc){throw 'Use a clean checkout or move the generated android/inc directory first'}
   java -jar .cache/apktool.jar d -p android/fw .cache/Incy.apk -o android/inc
   if($LASTEXITCODE){throw 'APK decode'}
   git apply --whitespace=nowarn --no-index --directory=android/inc --unidiff-zero android/values.patch android/values-ru.patch android/client.patch
   if($LASTEXITCODE){throw 'Android resource or client patch failed'}
   # 4.0.9: serverDescription and announce must stay in the model, outside the UI.
   $cards='ch/u0','ch/p2','xg/p0','zg/f0' | ForEach-Object {"android/inc/smali_classes3/$_.smali"}
   if(Select-String -LiteralPath $cards -SimpleMatch -Quiet -Pattern 'SubscriptionConfig$PremiumSettings;->a:Ljava/lang/String;','Subscription;->q:Ljava/lang/String;'){
      throw 'Unexpected subscription description or announcement in Android UI'
   }
   Push-Location android/inc
   try {
      Remove-Item -LiteralPath smali_classes3/wg/a0.smali
   }finally{Pop-Location}
   Copy-Item android/overlay/* android/inc -Force -Recurse
   Copy-Item shared/*.dat android/inc/assets/defaults
 }
}finally{Pop-Location}

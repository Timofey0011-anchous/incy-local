function Sign-PersonalBuild($src,$dest) {
 $bt="$env:ANDROID_HOME/build-tools/37.0.0"
 $dir=$env:INCY_SIGNING_DIR
 if(!$dir){throw 'Set INCY_SIGNING_DIR to the external directory with the original signing pair'}
 $env:INCY_MOD_PASS=ConvertTo-SecureString (Get-Content -LiteralPath "$dir/incymod.dpapi")|ConvertFrom-SecureString -AsPlainText
 & "$bt/zipalign.exe" -f -P 16 4 $src build/android/aligned.apk
 if($LASTEXITCODE){throw 'align'}
 & "$bt/apksigner.bat" sign --ks "$dir/incymod.p12" --ks-pass env:INCY_MOD_PASS --v4-signing-enabled false --out $dest build/android/aligned.apk
 if($LASTEXITCODE){throw 'sign'}
}

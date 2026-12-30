$ErrorActionPreference='Stop'
$env:JDK_JAVA_OPTIONS='--enable-native-access=ALL-UNNAMED'
$bt="$env:ANDROID_HOME/build-tools/37.0.0"
& "$bt/apksigner.bat" verify --print-certs build/final.apk | Select-String 'certificate SHA-256'
if($LASTEXITCODE){throw 'signature'}
& "$bt/zipalign.exe" -c -P 16 4 build/final.apk
if($LASTEXITCODE){throw 'align'}
function Get-EntryHash($e){$s=$e.Open();try{[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($s))}finally{$s.Dispose()}}
$z=[IO.Compression.ZipFile]::OpenRead("$pwd/build/final.apk")
$old=[IO.Compression.ZipFile]::OpenRead("$pwd/../.cache/Incy.apk")
try{
$libs=@($z.Entries | Where-Object FullName -like 'lib/*')
if(!$libs.Count -or $libs.Count -ne @($old.Entries | Where-Object FullName -like 'lib/*').Count){throw 'Native library count mismatch'}
foreach($name in 'classes.dex','classes2.dex','classes3.dex','classes4.dex'){
 if(!$z.GetEntry($name).Length){throw "Missing or empty $name"}
}
"libraries $($libs.Count)"
foreach($e in $libs){if((Get-EntryHash $e) -ne (Get-EntryHash $old.GetEntry($e.FullName))){throw $e.FullName}}
foreach($e in $z.Entries){if($e.FullName -match 'localtest|probe|beforetheme'){throw $e.FullName}}
foreach($e in $z.Entries | Where-Object FullName -match '^classes[34].dex$'){ $rd=[IO.StreamReader]::new($e.Open(),[Text.Encoding]::Latin1); if($rd.ReadToEnd().Contains('Llocal/inspector/Probe;')){throw 'probe'};$rd.Dispose()}
if((Get-EntryHash $z.GetEntry('res/xml/network_security_config.xml')) -ne (Get-EntryHash $old.GetEntry('res/xml/network_security_config.xml'))){throw 'Network configuration mismatch'}
}finally{$z.Dispose();$old.Dispose()}
& "$bt/aapt2.exe" dump xmltree build/final.apk --file res/xml/network_security_config.xml
if($LASTEXITCODE){throw 'network config'}
(Get-FileHash build/final.apk).Hash

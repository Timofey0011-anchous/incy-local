function New-LocalPinSource($platform) {
 $pin=$env:INCY_LOCAL_PIN
 if(!$pin){$pin=Read-Host 'Local PIN (4 digits)' -MaskInput}
 if($pin -cnotmatch '^[0-9]{4}$'){throw 'Expected four digits'}
 $bytes=[Text.Encoding]::UTF8.GetBytes($pin)
 if($platform -eq 'windows'){
   $digest=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes))
   (Get-Content Extra.java -Raw).Replace('@WIN_HASH@',$digest)|Set-Content build/Extra.java
   $env:INCY_TEST_PIN=$pin
 }else{
   $salt=[Security.Cryptography.RandomNumberGenerator]::GetBytes(16)
   $src=(Get-Content Panel.java -Raw).Replace('@SALT@',[Convert]::ToBase64String($salt))
   foreach($alg in 'SHA1','SHA256'){
     $key=[Security.Cryptography.Rfc2898DeriveBytes]::Pbkdf2($bytes,$salt,120000,[Security.Cryptography.HashAlgorithmName]::new($alg),32)
     $src=$src.Replace("@$alg@",[Convert]::ToBase64String($key))
   }
   $src|Set-Content build/android/Panel.java
 }
}

$originalDir = $pwd

$scriptPath = $MyInvocation.MyCommand.Path
$dir = Split-Path $scriptPath

cd $dir/..

./gradlew clean build

Write-Host "Output of build:"
ls module-server/build/libs

cd $originalDir

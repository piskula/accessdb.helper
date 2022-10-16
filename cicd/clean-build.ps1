$originalDir = $pwd
$destinationFolder = $Env:ACCESS_APP_DIR

$scriptPath = $MyInvocation.MyCommand.Path
$dir = Split-Path $scriptPath

cd $dir/..

./gradlew clean build

Write-Host "Output of build:"
ls module-server/build/libs


if (!(Test-Path -path $destinationFolder)) {New-Item $destinationFolder -Type Directory}
Get-ChildItem "module-server/build/libs" -Filter *SNAPSHOT.jar | Copy-Item -Destination "$destinationFolder\accessdb_helper_new.jar" -Force -PassThru

cd $originalDir

$originalDir = $pwd

$scriptPath = $MyInvocation.MyCommand.Path
$dir = Split-Path $scriptPath

cd $dir

git fetch --quiet
$local = git rev-parse HEAD
$remote = git rev-parse '@{u}'

if ($local -eq $remote) {
    Write-Host "There IS NO NEWER version then your actual:"
    git log -1

    cd $originalDir
    Exit 0
}

Write-Host "There IS NEW version, switching to that"
git merge '@{u}'

Write-Host "Triggering build:"
./clean-build.ps1

cd $originalDir

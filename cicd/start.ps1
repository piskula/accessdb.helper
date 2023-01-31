$destinationFolder = $Env:ACCESS_APP_DIR
cd $destinationFolder

# delete old jar file if there is newer and set the new one to be the default one
if ((Test-Path -Path accessdb_helper_new.jar -PathType Leaf)) {Move-Item accessdb_helper_new.jar accessdb_helper.jar -Force}

$logFileName = (Get-Date -Format "o").substring(0,16) | ForEach-Object { $_ -replace "[T:-]", "_" }
java -Xmx4g -XX:+HeapDumpOnOutOfMemoryError -verbose:gc -jar accessdb_helper.jar --server.port=8085 --logging.file.name="$destinationFolder\$logFileName.log"

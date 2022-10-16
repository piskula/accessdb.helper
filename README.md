# AccessDB Helper
This project is meant to help process data within Access Database.

## Build
To build `JAR` file just run `./gradlew clean build`. Resulting `JAR` file will appear inside
[module-server/build/libs](/module-server/build/libs) folder.

## Start
#### Setup
Inside [application.yml](/module-server/src/main/resources/application.yml) file you will find AccessDB connection setup.
```yaml
spring:
  datasource:
    url: "jdbc:ucanaccess://${ACCESS_DB_PATH};openExclusive=false;ignoreCase=true"
    password: "${ACCESS_DB_PASS}"
```

You can either override it directly there, or better set your environment variables `ACCESS_DB_PATH` and
`ACCESS_DB_PASS`.

#### Run
To start the application you need to run `java -jar [YOUR_FILE]` where `[YOUR_FILE]` is path to the `JAR` file built
in [section Build](#build).

## Host Machine quick setup
There is a folder [cicd](/cicd) (I know, optimistic name), where you will find some power-shell scripts, which can be
used to automate process of updating/building/running.
- [update.ps1](/cicd/update.ps1) will fetch changes from GIT and trigger next build script:
- [clean-build.ps1](/cicd/clean-build.ps1) which will trigger build and copy resulting JAR file into `ACCESS_APP_DIR`
directory
- [start.ps1](/cicd/start.ps1) will run jar file within `ACCESS_APP_DIR` directory
  - if you want, you can create link for starting this. Just right click `start.ps1`, choose `Create shortcut`. Then
  right-click created shortcut, and put `powershell.exe -ExecutionPolicy Bypass -File ` into Target field before
  script location

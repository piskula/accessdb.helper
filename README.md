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

tmp comment #1

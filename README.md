# AccessDB Helper
This project is meant to help process data within Access Database.

## Setup
Go to [application.yml](/src/main/resources/application.yml) file and specify/override path to your AccessDB and optionally password:
```yaml
spring:
  datasource:
    url: 'jdbc:ucanaccess://C:/Users/.../example.mdb;openExclusive=false;ignoreCase=true'
    password: 'pwd'
```

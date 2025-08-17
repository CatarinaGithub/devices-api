# Devices Api

## Overview

Devices Api project structure:

```
devices-api
├── Dockerfile
├── README.md
├── cicd
│   └── variables
│       ├── environment=dev
│       │   └── dev.yaml
│       ├── environment=pre
│       │   └── pre.yaml
│       └── environment=prod
│           └── prod.yaml
├── docker
│   └── mongo-init.js
├── docker-compose.yaml
├── mvnw
├── mvnw.cmd
├── pom.xml
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── catarina
│   │   │           └── devices
│   │   │               └── devices_api
│   │   │                   ├── DevicesApiApplication.java
│   │   │                   ├── config
│   │   │                   │   ├── DevicesApiMongoConfig.java
│   │   │                   │   └── MultipleMongoConfig.java
│   │   │                   ├── controller
│   │   │                   │   └── DeviceController.java
│   │   │                   ├── domain
│   │   │                   │   └── DeviceState.java
│   │   │                   ├── dto
│   │   │                   ├── entity
│   │   │                   │   └── Device.java
│   │   │                   ├── exception
│   │   │                   │   └── EntityNotFoundException.java
│   │   │                   ├── repository
│   │   │                   │   └── DevicesRepository.java
│   │   │                   └── service
│   │   │                       └── DeviceService.java
│   │   └── resources
│   │       ├── application.properties
│   │       └── config
│   │           └── application.yaml
│   └── test
│       └── java
│           └── com
│               └── catarina
│                   └── devices
│                       └── devices_api
│                           ├── DevicesApiApplicationTests.java
│                           ├── TestDevicesApiApplication.java
│                           └── TestcontainersConfiguration.java
└── target
    ├── classes
    │   ├── application.properties
    │   └── com
    │       └── catarina
    │           └── devices
    │               └── devices_api
    │                   └── DevicesApiApplication.class
    ├── generated-sources
    │   └── annotations
    └── maven-status
        └── maven-compiler-plugin
            └── compile
                └── default-compile
                    ├── createdFiles.lst
                    └── inputFiles.lst
```

## Documentation

REST API capable of persisting and managing device resources.

### Technologies

- ☕ **Java 21+** with **Maven 3.9+**
- 🗃️ **MongoDB** database
- 🐳 **Docker** containerized
- 🚀 **Spring Boot 3.3.2**

## Api Purpose

This API will provide the following capabilities:

- **Profiles**
  Obtain the user profile and security access information.

- **Packages**
  It allows returning available offering packages headers, packages and packages' details filtering by the provided input.

## Available APIs

In order to guarantee the purpose, the following APIs are available:

| HTTP Method | CRUD   | Path                          |
|:------------|:-------|:------------------------------|
| POST        | Create | /api/devices                  |
| PUT         | Update | /api/devices/{id}             |
| DELETE      | Delete | /api/devices/{id}             |
| GET         | Read   | /api/devices                  |
| GET         | Read   | /api/devices/{id}             |

## Environment Setup

### Local Environment Setup

This guide walks you through setting up and verifying the local development environment for the devices-api application.

#### 🐳 1. Start MongoDB with Docker
- Open Docker Desktop
- Launches **mongodb** service defined in your docker-compose.yaml file.
  <br> `docker-compose up mongodb -d`
#### 🧪 2. Test MongoDB Connection
- Connect via MongoDB Shell inside the running **devices-mongodb** container.
- Authenticates using the admin user and password123.
- Allows you to manually inspect the database and confirm it's accessible.
  <br> **On Windows (Git Bash):**
  <br> `winpty docker exec -it devices-mongodb mongosh --username admin --password password123`
  <br> **On Linux/macOS:**
  <br> `docker exec -it devices-mongodb mongosh --username admin --password password123`
#### 🧵 3. Start the Application
- From the **devices-api** directory, run:
  <br> `./mvnw spring-boot:run`
  <br> 🔧 Java options:
  <br> - JRE: sdk21
  <br> - Environment variables:
  <br> `SPRING_DATA_MONGODB_HOST=localhost; SPRING_PROFILES_ACTIVE=dev`
  <br> 🧠 VM options:
  <br> `-Dspring.profiles.active=dev -Xdebug -Dspring.devtools.restart.enabled=true`
- ✅ Expected logs:
  <br>Started DevicesApiApplication in x seconds
  <br>Tomcat started on port 8080
#### 🩺 4. Verify API Startup
- Run the health check:
  <br> `curl http://localhost:8080/actuator/health`
- ✅ Expected response: {"status":"UP"}
#### 🧪 5. API Testing
To test all API endpoints, refer to the file [API_TESTS.md](./API_TESTS.md).

This file includes:
- Curl commands for every endpoint
- Mandatory validation tests
- Expected response codes

Execution Steps:
- Start with the POST requests to create some test devices.  
  **Note:** the returned IDs — you'll need them for the other tests.  
- Run the basic tests (GET, PUT, PATCH, DELETE).  
- Test the validations (those marked with ❌) to confirm they fail as expected.

**Important Tip:** When executing the POST requests, the response should include an `id` (or `_id`) field. Use that value to replace `{DEVICE_ID}` in the other commands.
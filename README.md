# CloudProcure Procurement Service

Procurement microservice for the **ProcureFlow Enterprise Procurement System**, developed for the ITS 2130 - Enterprise Cloud Architecture final project.

## Submission Information

- **Student Name:** Thenuri Nethangi Nanayakkara
- **Student ID:** 241711017
- **Module:** ITS 2130 - Enterprise Cloud Architecture
- **GCP Project ID:** `procureflow-eca`
- **Primary Region:** `us-central1`

## Parent Repository

This repository is included as a Git submodule of the CloudProcure Services super-repository:

https://github.com/thenurinethangi/cloudprocure-services

## Live Application

https://procureflow-frontend-7vni4yihhq-uc.a.run.app

## Purpose

The Procurement Service manages the purchasing request lifecycle.

Main responsibilities include:

- Departments
- Purchase requests
- Purchase request line items
- Approval decisions
- Supplier assignment
- Purchase request attachments
- Request lifecycle operations

## Technology Stack

- Java 25
- Spring Boot 4.1.0
- Spring Data JPA
- PostgreSQL
- Flyway
- Spring Cloud Config Client
- Eureka Client
- Google Cloud Storage
- Spring Boot Actuator

## API

Base paths:

- `/api/procurement/requests`
- `/api/procurement/departments`
- `/api/procurement/activity`

Default application port:

`8081`

Health endpoint:

`/actuator/health`

## Data and Cloud Integration

PostgreSQL is hosted using **Google Cloud SQL**.

Purchase request attachments are stored in the private Google Cloud Storage bucket used by the project.

Uploaded files are accessed through backend APIs rather than exposing the bucket publicly.

## GCP Deployment

The service is deployed to Google Compute Engine using:

- Managed Instance Group
- Multiple VM instances
- Multi-zone deployment
- Autoscaling
- Instance Template
- Health Check
- Custom VPC
- Cloud NAT
- Service Account
- PM2 process management

The service loads centralized configuration from Config Server and registers with Eureka for service discovery.

## Setup / Getting Started

### Prerequisites

- Java 25
- PostgreSQL
- Maven Wrapper included with the project
- Config Server
- Eureka Server

### Build and Test

Windows:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

Linux/macOS:

```bash
./mvnw clean test
./mvnw clean package
```

### Run Locally

Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="local"
$env:DB_USERNAME="<LOCAL_PROCUREMENT_USER>"
$env:DB_PASSWORD="<LOCAL_PROCUREMENT_PASSWORD>"
$env:CONFIG_SERVER_URL="http://localhost:8888"

.\mvnw.cmd spring-boot:run
```

Default port:

```text
8081
```

Health endpoint:

```text
http://localhost:8081/actuator/health
```

Production database credentials, Google Cloud configuration, and service endpoints are supplied externally and are not stored in Git.

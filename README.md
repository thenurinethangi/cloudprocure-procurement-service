# CloudProcure Procurement Service

## Submission identity

- Student Name: `<STUDENT_NAME>`
- Student Number: `<STUDENT_NUMBER>`
- Slack Handle: `<SLACK_HANDLE>`
- GCP Project ID: `<GCP_PROJECT_ID>`

## Role and stack

Java 25, Spring Boot 4.1.0, Spring Data JPA, PostgreSQL, Flyway, Config/Eureka clients, GCS, Firestore, and Actuator. The service owns departments, purchase requests/items, approval decisions, attachment metadata, request lifecycle rules, and bounded activity reads.

Public APIs are under `/api/procurement/requests`, `/api/procurement/departments`, and `/api/procurement/activity`. Order-only idempotent callbacks live under `/internal/procurement` and are never Gateway routes.

## Build, test, and run

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
$env:SPRING_PROFILES_ACTIVE='local'
$env:DB_USERNAME='<LOCAL_PROCUREMENT_USER>'
$env:DB_PASSWORD='<LOCAL_PROCUREMENT_PASSWORD>'
$env:CONFIG_SERVER_URL='http://localhost:8888'
.\mvnw.cmd spring-boot:run
```

Default port/health: `8081`, `/actuator/health`. Local storage uses `LOCAL_STORAGE_ROOT`; all local business services should use the same absolute development-only `ACTIVITY_LOG_PATH`. Production requires `DB_HOST`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `GCP_PROJECT_ID`, `GCS_BUCKET_NAME`, and optional `FIRESTORE_DATABASE_ID`, supplied outside Git. GCS is private and downloads are backend streamed.

No authentication is implemented. Local actors use development headers; production `ActorProvider` does not trust them. Actor/audit fields remain ready for future Spring Security principals and the approved roles.

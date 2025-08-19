## CaseStudyEligibilityServiceApplication

## About

The service provides client eligibility.
##  Running the Service Locally

To run the service locally, create a database container with the following command:

```bash
podman run -d --name case-study-db \
  -e POSTGRES_DB=case_study \
  -e POSTGRES_USER=orders \
  -e POSTGRES_PASSWORD=Passw0rd#1 \
  -p 5433:5432 postgres:16.9
```
For mock external services, you can use the mockAll pofile. This is useful for testing purposes.


## Testcontainers

Testcontainers are used for testing and local development. Ensure Docker or Podman is running on your local machine.


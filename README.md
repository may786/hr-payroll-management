# PeopleLedger — HR and payroll demo

Spring Boot / Java employee directory, monthly gross-net preview, and relational H2 statement history. Integer minor units avoid floating-point currency errors. Responsive browser UI, REST API, validation and a unique database constraint for one statement per employee/month.

## Run
JDK 17+ and Maven:
```sh
mvn spring-boot:run
mvn test
```
Navigate to http://127.0.0.1:8080. Enter fictional employee details. The file database is stored in data/.

Endpoints: GET/POST /api/employees; POST /api/employees/{id}/statements/preview; POST /api/employees/{id}/statements; GET /api/statements.

This is a simplified manual gross-minus-deductions educational calculator, not statutory payroll software. Tax, local law, leave, benefits, identity, approval workflows, encryption and production security are not implemented. Do not enter sensitive employee details. Application is bound to localhost. AI-assisted portfolio starter; Core payroll calculations passed four local Java compiler smoke checks; Maven was unavailable, so the Spring Boot build and JUnit suite were not run.

## Continuous integration

[![CI](https://github.com/may786/hr-payroll-management/actions/workflows/ci.yml/badge.svg)](https://github.com/may786/hr-payroll-management/actions/workflows/ci.yml)

The GitHub Actions workflow is configured for pushes, pull requests and manual runs. To reproduce the automated verification locally after satisfying the setup prerequisites:

```sh
mvn -B test
```

A configured workflow is not evidence that a run succeeded; check the Actions tab for the latest result. This repository is a portfolio demonstration, not a production deployment.

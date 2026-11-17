# Project: EEI6369 Lab Assessment 1 (OUSL) – Production-ready cloud architecture & DevSecOps on AWS

Individual university assessment. Deadline: 20 Nov 2026. It is followed by a live demo and a technical viva, so all code must be simple, readable, well-commented and explainable line by line.

## Application

- Java Spring Boot REST API, Maven (use the Maven wrapper: `./mvnw` on Linux/Mac, `mvnw.cmd` on Windows).
- Spring Boot parent 4.1.2 (Spring Boot 4: modular starters such as `spring-boot-starter-webmvc`, Jackson 3, test auto-configure packages moved). Target Java 17 (assessment requirement).
- Project / repository name `eei6369-student-api`. groupId `com.eei6369_lab`, artifactId `student-api`, base package `com.eei6369_lab.studentapi`, main class `StudentApiApplication`.
- GitHub repository: private repo eei6369-student-api (owner: <MY_GITHUB_USERNAME>), default branch main.
- Docker image name, ECR repository name and `spring.application.name`: `student-api`.
- Domain: Student Management. Entity `Student(id, name, email, course)` with CRUD endpoints under `/api/students`.
- Config file: `src/main/resources/application.yaml`. DB credentials come ONLY from environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Never hard-code secrets.
- Spring Boot Actuator `/actuator/health` must return exactly `{"status":"UP","components":{"db":{"status":"UP"}}}` (show-components always, show-details never, diskspace and ping indicators disabled).
- Unit tests run against in-memory H2 (`src/test/resources/application.yaml`) so CI does not need a real database. JaCoCo produces coverage for SonarCloud.
- Built jar name: `target/app.jar` (finalName `app`).

## AWS (already created manually in the console)

- Region: ap-southeast-2 (Sydney). Free plan account (Sign up for AWS new experience, project-based).
- VPC `eei6369-lab-vpc-vpc` (`vpc-0b2a67cc5451ec5eb`), 10.0.0.0/16.
- Public subnet `eei6369-lab-vpc-subnet-public1-ap-southeast-2a` 10.0.0.0/20 (route 0.0.0.0/0 -> IGW).
- Private subnets `eei6369-lab-vpc-subnet-private1-ap-southeast-2a` 10.0.128.0/20 and `eei6369-lab-vpc-subnet-private2-ap-southeast-2b` 10.0.144.0/20 (route table `eei6369-lab-vpc-rtb-private`, local route only).
- Security groups:
  - `EEI6369-LAB-EC2-SG` (`sg-0d5c480fd040989ec`) allows inbound TCP 22 from the administrator's IP only and TCP 8080 from 0.0.0.0/0.
  - `EEI6369-LAB-RDS-SG` (`sg-02ac807cec28e5ec7`) allows inbound TCP 5432 only from the source security group `EEI6369-LAB-EC2-SG` (`sg-0d5c480fd040989ec`); no CIDR sources, no public access.

# Eruplan Server

[![CI](https://github.com/MGiordano202/eruplanserver_swd/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/MGiordano202/eruplanserver_swd/actions/workflows/ci.yml)
[![codecov](https://codecov.io/gh/MGiordano202/eruplanserver_swd/branch/main/graph/badge.svg)](https://codecov.io/gh/MGiordano202/eruplanserver_swd)
[![Mutation Testing](https://github.com/MGiordano202/eruplanserver_swd/actions/workflows/mutation.yml/badge.svg?branch=main)](https://github.com/MGiordano202/eruplanserver_swd/actions/workflows/mutation.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=MGiordano202_eruplanserver_swd&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=MGiordano202_eruplanserver_swd)

<p align="center"><img src='https://i.postimg.cc/G3YX9jYR/logo-eruplan.png' alt="Eruplan Logo" height="400"></p>


## 👥 Authors

- **Angelo Antonio Prisco** - [AngeloAntonioPrisco](https://github.com/AngeloAntonioPrisco) as PM.
- **Cristian Ranieri** - [CristianRanieri](https://github.com/CristianRanieri) as PM.
- **Christian Comiato** - [ChristianComiato](https://github.com/christiancomiato) as Developer & Tester.
- **Salvatore Mastellone** - [SalvatoreMastellone](https://github.com/Salvatore-Mastellone) as Developer & Tester .
- **Camilla Piceda** - [CamillaPiceda](https://github.com/camilla554) as Developer & Tester.
- **Manuel Giordano** - [ManuelGiordano](https://github.com/MGiordano202) as Developer & Tester.
- **Francesco Antonio Di Flumeri** - [FrancescoDiFlumeri](https://github.com/FreeKaraZero) as Developer & Tester.
- **Alessandro Ferrara** - [AlessandroFerrara](https://github.com/aferrara206-alt) as Developer & Tester.
- **Salvatore Grimaldi** - [SalvatoreGrimaldi](https://github.com/salvatoregrimaldi03) as Tester.
- **Ciro Esposito** - [CiroEsposito](https://github.com/ciroesposito04) as Tester.
- **Lorenzo Di Riso** - [LorenzoDiRiso](https://github.com/ldiriso4) as Tester.
- **Gennaro Francesco Coppola** - [GennaroFrancescoCoppola](https://github.com/valufra) as Tester.
- **Alfonso Lamberti** - [AlfonsoLamberti](https://github.com/alfonsoobit) as Tester.


We are all students at **University of Salerno (UNISA)**. PMs are currently enrolled in the Master's program in **Software Engineering**, while all testers are enrolled in the Bachelor’s degree program in Computer Science.

## 💡 What is it?
**Eruplan Server** is the official backend system for the Eruplan ecosystem. It is a RESTful API built with **Java** and **Spring Boot** that manages data consistency, business logic, and communication between the database and the client applications.

The architecture is divided into specific modules to handle different aspects of the civil protection domain:
- **GNF (Family Unit Management):** Handles family members, invitations, housing, and vehicles.
- **GPE (Evacuation Plan Management):** Manages danger zones (polygons), safe zones, and generates evacuation plans.
- **GSE (Historical Evacuation Management):** Provides data on past volcanic eruptions and evacuation logs.
- **GUM (Mobile User Management):** Handles citizen registration and authentication.
- **GUW (Web User Management):** Handles civil protection operator authentication.
- **Notification System:** Integrated with Firebase Admin SDK to send broadcast alerts.

## ⚙️ Local Configuration
The application requires specific **Environment Variables** to run. These are referenced in `src/main/resources/application-local.properties` and `FirebaseConfig.java`.

| Variable | Description | Example Value |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Defines the active profile. | `local` |
| `FIREBASE_CREDENTIALS` | JSON content of the Firebase Service Account. | `{"type": "service_account", ...}` |
| `LOCAL_DATASOURCE_URL` | JDBC URL for the local MySQL database. | `jdbc:mysql://localhost:3306/eruplan_db` |
| `LOCAL_DATASOURCE_ROOT` | Local database username. | `root` |
| `LOCAL_DATASOURCE_PASSWORD` | Local database password. | `password` |

## 🚀 How to try it
The server is a Java application managed by Maven.

### Prerequisites
- **Java Development Kit (JDK) 21**
- **Maven**
- **MySQL** (for local development)

### Run locally
1. **Clone the repository:**
   ```bash
   git clone [https://github.com/T-R-M-V-spin-off/eruplanserver.git](https://github.com/T-R-M-V-spin-off/eruplanserver.git)
2. **Database Setup: Ensure MySQL is running locally.**


3. **Configure Environment: Set the environment variables listed in the Configuration section.**


4. **Build and Run:**
    ```bash
    mvn clean install
    mvn spring-boot:run

### API Endpoints Structure
Each module exposes its endpoints under its own path, directly on the server root.
* **Base URL:** `http://localhost:8080/`

**Key Routes:**
* **Mobile Users:** `/gestoreUtentiMobile/login`, `/gestoreUtentiMobile/registra`
* **Web Operators:** `/gestoreUtentiWeb/login`
* **Family Management:** `/gestoreNucleo/membri`, `/gestoreNucleo/invita`
* **Plans:** `/gestorePiani/genera`
* **History:** `/gestoreStorico/eruzioni`, `/gestoreStorico/piani/{idPiano}`
* **Health check:** `/utenti/` (returns a greeting) and `/actuator/health`

## ☁️ Deployment
After every successful CI run on `main`, the `.github/workflows/docker-build.yml` workflow builds the Docker image and publishes it to Docker Hub (see [Docker.md](Docker.md)). The previous Azure Web Apps workflow was removed because the original Azure environment is no longer available (see [CICD.md](CICD.md)).

## 🛠 Built With
- [Java 21](https://www.oracle.com/java/) - Core language.
- [Spring Boot 4.1.3](https://spring.io/projects/spring-boot) - Backend framework.
- [Maven](https://maven.apache.org/) - Build tool.
- [MySQL](https://www.mysql.com/) - Local Database.
- [SQL Server](https://www.microsoft.com/sql-server) - Azure Database.
- [Firebase Admin SDK](https://firebase.google.com/) - Push notifications.
- [JSON Simple](https://github.com/fangyidong/json-simple) - JSON processing.
- [Lombok](https://projectlombok.org/) - Boilerplate code reduction.

## 🔗 Related resources
- [Eruplan Web Client](https://github.com/T-R-M-V-spin-off/eruplanwebclient) - The official web frontend.
- [Eruplan Mobile Client](https://github.com/T-R-M-V-spin-off/eruplanmobileclient) - The official mobile app.

## 🧪 Testing
The test suite (JUnit 6 and Mockito 5) runs with `mvn test` and needs no database or credentials: unit tests mock every external dependency, web tests check the HTTP layer with MockMvc and persistence tests use an in-memory H2 database. The strategy, the FIRST principles applied and the defects found are described in [testing.md](testing.md).

## 📊 Coverage
Code coverage is measured with JaCoCo. `mvn clean verify` runs the tests, writes the report to `target/site/jacoco/index.html` and fails if a package goes below 80% line, 75% branch or 100% class coverage. Configuration, results and improvement plan are in [coverage.md](coverage.md).

## 🧬 Mutation Testing
Mutation testing is done with PITest. `mvn test-compile org.pitest:pitest-maven:mutationCoverage` injects faults into services, controllers and utilities, writes the report to `target/pit-reports/index.html` and fails if the mutation score or line coverage goes below 80%. Configuration, results and improvement plan are in [mutation.md](mutation.md).

## 📐 Formal Verification (JML)
Validators, utilities and some entities carry JML contracts (preconditions, postconditions, invariants), checked with OpenJML. `scripts/jml/verify.sh` delomboks the sources, runs the static checker (ESC) and the runtime assertion checker (RAC), and writes the logs to `target/jml/`. Specifications and results are in [verification.md](verification.md).

## 🐳 Docker
The application and its MySQL database can be run with Docker Compose (`docker compose up -d --build`). Images, secrets management, health checks and the anti-patterns avoided are described in [Docker.md](Docker.md).

## 🔁 CI/CD
The CI/CD pipeline is documented in [CICD.md](CICD.md).
## ⏱️ Microbenchmarking
Microbenchmarks (JMH with the AMBER extension) are built with `./mvnw -Pbenchmarks package` and run with `java -jar target/benchmarks.jar`. Methods, configuration, results and bottlenecks are in [benchmarking.md](benchmarking.md).

## 🔒 Security
Code security is checked on every pull request to `main` with CodeQL (suite `security-and-quality`), secret scanning with push protection and Dependabot; the CI fails on High or Critical alerts. Configuration, security policy and alert metrics are in [security.md](security.md).

## 🛡️ Secret scanning, vulnerability management and code quality
The CI also scans each push and pull request for hardcoded secrets with GitGuardian (`ggshield`), checks the Maven dependencies (direct and transitive) with Snyk, failing on High or Critical vulnerabilities, and analyses code quality and coverage with SonarQube Cloud. Integration, findings and quality metrics are in [Security_and_Quality.md](Security_and_Quality.md).

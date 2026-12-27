# URA Tax Portal (student project)

[![CI](https://github.com/KJoelMubuuke/URA_webapp_dm/actions/workflows/ci.yml/badge.svg)](https://github.com/KJoelMubuuke/URA_webapp_dm/actions/workflows/ci.yml)

A web application that models how a taxpayer declares tax, has it assessed, pays it and receives a clearance certificate.

> **This is a learning project. It is not affiliated with or endorsed by the Uganda Revenue Authority**, and it processes no real payments. Do not enter real personal or tax information.

## How it works

```mermaid
stateDiagram-v2
    [*] --> DECLARED: taxpayer declares
    DECLARED --> ASSESSED: officer sets the amount
    DECLARED --> REJECTED: officer gives a reason
    ASSESSED --> PARTIALLY_PAID: part payment
    ASSESSED --> PAID: full payment
    PARTIALLY_PAID --> PAID: balance cleared
    PAID --> [*]: clearance certificate issued
```

| Role | Can do |
|---|---|
| Taxpayer | Register, declare tax, pay in full or in parts, follow the status |
| Tax officer | Assess or reject declarations |
| Clearance officer | Issue certificates for fully paid taxes and verify them |
| Admin | Everything both officers can do |

## Architecture

The code is split into layers. Dependencies point inwards only, and `ArchitectureTest` fails the build if that rule is broken.

```
src/main/java/org/ura/
├── domain/
│   ├── model/        # Tax, Taxpayer, Payment... and the business rules
│   └── port/         # What the domain needs from storage (interfaces)
├── application/      # Use cases: declare, assess, pay, issue clearance
├── infrastructure/   # Hibernate, BCrypt, command-line tools, wiring
└── web/              # Faces page beans and the access filter
```

`Tax` has no setters for its status or amounts. The only way to change it is through `assess`, `reject` and `pay`, which check the rules.

**A deliberate compromise:** the domain classes carry JPA annotations. Separate persistence classes would be purer, but would double the number of classes and add mapping code this project does not need.

## Design decisions

- **One transaction per use case.** A payment, the new balance and the audit entry are saved together or not at all.
- **Row locking.** The tax record is re-read under a lock before every change, so two simultaneous payments cannot both be checked against the same balance. A test runs exactly this case.
- **Access is checked twice.** `AuthenticationFilter` protects the pages, and the domain checks the user's role again.
- **Sign-in** uses BCrypt, gives the same message for an unknown email and a wrong password, and changes the session ID.
- **`BigDecimal` for money**, to avoid floating-point rounding errors.

## Tech stack

Java 21, Jakarta Faces 4 with PrimeFaces 14, CDI (Weld), Hibernate 6, MySQL 8, Maven, Tomcat 10.1. Tests use JUnit 5, ArchUnit and H2.

## Run it locally

You need Java 21, Maven, MySQL 8 and Tomcat 10.1.

1. Set the database password where Tomcat can read it, for example in `CATALINA_BASE/bin/setenv.sh`. `DB_USER` defaults to `root` and `DB_URL` to a local `ura_tax_db` database, which is created on first use.

   ```bash
   export DB_PASSWORD='your database password'
   ```

2. Build, then copy the WAR to Tomcat:

   ```bash
   mvn package
   cp target/URA_Tax-1.0-SNAPSHOT.war /path/to/tomcat/webapps/URA_Tax.war
   ```

3. Open <http://localhost:8080/URA_Tax/> and register as a taxpayer.

4. Staff accounts are created from the command line, never from the website. `STAFF_ROLE` is `TAX_OFFICER`, `CLEARANCE_OFFICER` or `ADMIN`:

   ```bash
   STAFF_EMAIL=officer@example.com STAFF_PASSWORD='choose-a-long-password' STAFF_ROLE=TAX_OFFICER \
     mvn -q compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java \
     -Dexec.mainClass=org.ura.infrastructure.cli.CreateStaffUser
   ```

## Tests

```bash
mvn test
```

| Test | Covers |
|---|---|
| `TaxTest` | Business rules alone, with no database |
| `ApplicationTest` | Full use cases on an in-memory database, including rollback and simultaneous payments |
| `ArchitectureTest` | The dependency rules between layers |

## Known limitations

- Payments are recorded, not sent to a payment provider.
- Hibernate creates the tables automatically. A production system would use versioned migrations.
- There is no password reset.

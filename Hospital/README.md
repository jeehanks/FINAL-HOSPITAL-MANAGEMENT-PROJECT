# Smart Hospital Management System

## Structure
- `src/hospital/model`      entities and enums, grouped by topic:
    - `person` (Person, Staff, Patient and the 5 staff roles)
    - `setup` (Department, HospitalSettings)
    - `appointment`, `queue`, `clinical`, `pharmacy`, `billing`
- `src/hospital/service`    business logic (Management classes)
- `src/hospital/repository` file storage
- `src/hospital/exception`  custom exceptions
- `src/hospital/gui`        Swing screens
- `test/`                   unit and integration tests
- `data/`                   runtime data files

Every file has an `// Owner: M1..M4` comment.

## Rules
- `gui` calls `service`. `service` uses `model` and `repository`.
- `model` and `service` never import anything from `gui`.

## Build and run
    javac -d out $(find src -name "*.java")
    java -cp out hospital.Main

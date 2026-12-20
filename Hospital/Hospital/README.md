## Getting Started

Welcome to the VS Code Java world. Here is a guideline to help you get started to write Java code in Visual Studio Code.

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).

---

# Smart Hospital Management System

## Packages (`src/hospital`)
- `model`: entities and enums, grouped by topic: `person`, `setup`, `appointment`, `queue`, `clinical`, `pharmacy`, `billing`
- `service`: business logic (Management classes)
- `repository`: file storage
- `exception`: custom exceptions
- `gui`: Swing screens

Every file has an `// Owner: M1..M4` comment.

## Rules
- `gui` calls `service`. `service` uses `model` and `repository`.
- `model` and `service` never import anything from `gui`.

## Run
Open this folder in VS Code (File > Open Folder, choose `hospital-project-v3` itself), then run `src/hospital/Main.java`.

Or from a terminal:

    javac -d bin $(find src -name "*.java")
    java -cp bin hospital.Main

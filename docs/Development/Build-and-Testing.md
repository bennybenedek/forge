# Build and testing

Run Maven commands from the repository root unless noted. Forge requires Java 17+ and Maven 3.8.1+.

See the [IntelliJ setup guide](IntelliJ-setup/IntelliJ-setup.md) for launch configurations and JVM flags, and [Android builds](Android-Builds.md) for Android SDK and packaging requirements.

## Setup

- `mvn -v` - verify Maven and Java toolchain.
- `mvn -U -B clean -P windows-linux install` - initial dependency/bootstrap build profile.

## Full project

- `mvn clean install` - full clean build with tests.
- `mvn test` - run tests only.
- `mvn validate` - run validation phase (includes checkstyle execution in this repo).
- `mvn checkstyle:check` - run checkstyle directly.
- `mvn clean install -DskipTests` - package while skipping test execution.
- `mvn clean install -Dmaven.test.skip=true` - skip test compilation and execution.

## Module-targeted builds

- `mvn -pl forge-gui-desktop -am clean install` - desktop module with required dependencies.
- `mvn -pl forge-gui-android -am clean install` - android module with dependencies.
- `mvn -pl forge-game -am test` - test a specific module and upstream modules.
- Preferred default when explicitly asked to run tests from an IntelliJ PowerShell terminal:
  `mvn --% -pl forge-gui-desktop -am -U -B clean test`

## Run a single test class

- Direct single-class execution in this repo can be unreliable with the current TestNG/PowerMock setup, especially from IntelliJ's built-in TestNG runner.
- Prefer the module-scoped default above unless the user specifically asks for narrower targeting.
- If narrowing to a class from a PowerShell terminal, start from:
  `mvn --% -pl forge-gui-desktop -am -Dtest=GameEventSerializationTest -Dsurefire.failIfNoSpecifiedTests=false test`

## Run a single test method

- If method-level targeting is explicitly requested from a PowerShell terminal, start from:
  `mvn --% -pl forge-gui-desktop -am -Dtest=GameEventSerializationTest#testAllGameEventFieldsAreSerializable -Dsurefire.failIfNoSpecifiedTests=false test`

## Test framework notes

- Tests use TestNG annotations (`org.testng.annotations.Test`) in this codebase.
- Surefire is configured in root `pom.xml` and adds required JVM `--add-opens` flags.
- CI runs `mvn -U -B clean test` (see the [test workflow](../../.github/workflows/test-build.yaml)).
- IntelliJ's built-in TestNG runner may fail to discover or execute some Forge tests; prefer Maven/Surefire-based runs from the terminal.

## Test placement and scope

- Existing tests are concentrated in `forge-gui-desktop/src/test/java`.
- Current distribution is heavily skewed toward `forge-gui-desktop`; `forge-gui` currently has no test tree, and `forge-game` only has a very small number of tests.
- When adding tests for logic in `forge-gui` or Rogue Commander code, prefer placing them in `forge-gui-desktop/src/test/java` unless there is already a stronger module-local test pattern in the touched module.
- Mirror the production package in the test package when possible (for example `forge.gamemodes.rogue.*` tests under `forge-gui-desktop/src/test/java/forge/gamemodes/rogue/`).
- Many files under `src/test/java` are shared test infrastructure or harness utilities, not standalone test classes; do not assume every file there should contain `@Test` methods.
- The existing suite mainly covers simulation/integration flows, AI behavior, card database loading/mocking, deck parsing/generation, helper/logic classes, and contract-style checks such as serialization.
- Direct Swing/UI coverage exists, but it is sparse and not the dominant pattern; do not default to button-click or window-visibility tests when a logic-level test would cover the change more reliably.
- Minimal-logic or data-oriented classes are usually tested only when they protect an important contract or regression surface (for example serialization/network behavior), not by default just because a class exists.
- If a test needs loaded cards, `FModel`, or card database access, prefer extending the existing card test bases such as `CardMockTestCase` or `CardDbCardMockTestCase` instead of building custom bootstrap code.

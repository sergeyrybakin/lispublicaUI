# Test data and environment

Fixed inputs and expected messages: [src/test/java/testdata/TestData.java](../../src/test/java/testdata/TestData.java).
Runtime data generator: [src/test/java/utils/RandomUtils.java](../../src/test/java/utils/RandomUtils.java).

## Lifecycle and isolation
Browser lifecycle: [src/test/java/tests/BaseTest.java](../../src/test/java/tests/BaseTest.java).
Closing the browser is not server-side cleanup. No account deletion, database reset or API cleanup fixture is generated.
Registration changes persistent application data; a repeated username may already exist. Do not delete users or weaken expected results to obtain a pass.
Do not assume parallel isolation or a clean database; establish the actual SUT state before diagnosing a data failure.

## Environment
Current target: `https://runeheim.ru/`.
Configuration locations: [src/test/java/config/TestConfig.java](../../src/test/java/config/TestConfig.java), [src/test/java/tests/LoginTest.java](../../src/test/java/tests/LoginTest.java), [src/test/java/tests/RegistrationTest.java](../../src/test/java/tests/RegistrationTest.java), [src/test/java/tests/LogoutTest.java](../../src/test/java/tests/LogoutTest.java), [src/test/java/tests/HomeTest.java](../../src/test/java/tests/HomeTest.java).
The harness adds no BASE_URL env override, dotenv loader, Docker stand or remote-browser service.
Before changing a target, inspect the linked configuration and keep the application's path prefix.
This URL is configuration, not authorization to access the external SUT.
Keep secrets in approved environment/CI secret storage; never copy credentials or tokens into knowledge files.

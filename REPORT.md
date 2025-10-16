# Lab 2 Web Server -- Project Report

## Description of Changes
### Customize the Whitelabel Error Page
For the first task, custom HTML templates for errors were added. Specifically:
- Created separate HTML templates for:
    - 404 Not Found (`404.html`)
    - 500 Internal Server Error (`500.html`)
    - Generic errors (e.g., 505 HTTP Version Not Supported, 418 I'm a teapot)
- Added a global CSS stylesheet (`styles.css`) to provide consistent styling across all error pages, including typography, colors, spacing, and buttons.
- Implemented `TestErrorController` with endpoints to simulate server errors (500), unsupported HTTP versions (505), and generic errors (418). These endpoints are used for integration testing.
- Developed `PageErrorIntegrationTest` to verify that each error template is returned correctly and contains the expected HTML content.
- Added KDoc documentation for the controller and test classes to clarify their purpose and functionality.

### Time Endpoint
- Implemented `TimeController` and `TimeService` to provide the current server time via the `/time` endpoint following the given guide.
- Created a `TimeDTO` data class for serializing the current time in JSON format following the given guide.
- Added unit and integration tests:
    - **Unit Test (`TimeControllerUnitTest`)**: Uses a mocked `TimeProvider` to verify that `TimeController` returns a predictable, fixed timestamp.
    - **Integration Test (`TimeControllerIntegrationTest`)**: Uses `TestRestTemplate` to make an HTTP request to `/time` and validates the response status, content type, and that the returned timestamp is valid.

### Enable HTTP/2 and SSL Support
- A self-signed certificate was created following the instructions from the script via WSL.
- A PKCS12 keystore file containing both the certificate and the private key was generated, and the application.yml file was created.
- After that, it was necessary to download an updated version of Curl that included nghttp2, and the manual verifications were successfully executed, producing the expected responses.

## Technical Decisions
- **Spring Boot Integration**: Used `@RestController` and `ResponseStatusException` to simulate specific HTTP errors while leveraging Spring Boot’s error handling mechanism.
- **Template Structure**: Chose to use simple HTML templates linked with a common CSS file to maintain a consistent look and feel across error pages.
- **Integration Testing**: Used `TestRestTemplate` and `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` to perform end-to-end tests of error page rendering and the `/time` endpoint.
- **Unit Testing**: Used Mockito to mock `TimeProvider` in unit tests, allowing deterministic verification of controller logic without depending on system time.
- **Custom Error Messages**: Designed meaningful messages and navigation buttons for users to improve user experience when an error occurs.

## Learning Outcomes
- Learned how to replace Spring Boot’s default Whitelabel error page with custom templates.
- Learned to simulate server-side and HTTP errors in a controlled environment for testing purposes.
- Learned how to use parameterized tests on Spring Boot.

## AI Disclosure
### AI Tools Used
- ChatGPT in temporary chat mode

### AI-Assisted Work
- Code and Documentation Generation
  - HTML & CSS Templates: Generated HTML templates and CSS styles for custom error pages (≈90% AI-generated).
  - KDoc Documentation: Created KDoc documentation for Kotlin classes and test methods (≈60% AI-generated, including multiple revisions and manual adjustments). 
  - English Review: Reviewed and refined English phrasing in code comments, documentation, and the project report (≈20% AI-generated after manual edits).

- Explaining Errors
  - Test Failures: Explained integration test failures and suggested possible fixes (≈10% of test code AI-generated; most explanations, limited code impact).
  - Build & Style Checks: Analyzed ./gradlew check output and interpreted style violations (AI provided guidance on fixes rather than generating code).

- Other uses:
  - Resource Guidance: Pointed to helpful external resources such as:
    - [Baeldung Spring Boot Custom Error Page](https://www.baeldung.com/spring-boot-custom-error-page).
    - [Spring Boot Testing Documentation](https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc.error-handling.error-pages).
    - [Parametrized Tests](https://www.baeldung.com/parameterized-tests-junit-5).
  - Testing Strategy: Suggested creating a dedicated controller to simulate error scenarios.
  - Test Optimization: Recommended using parameterized tests in PageErrorIntegrationTest to reduce redundancy.

### Original Work
#### Describe work done without AI assistance
- Error page test code.
- Error page test controller.
- TimeController unit and integration tests.
#### Your understanding and learning process
- For error page testing, I started with a simple 404 test and then added custom templates for other HTTP errors
(500, 505, and generic). ChatGPT suggested creating a dedicated TestErrorController to simulate these errors safely and
later proposed refactoring the tests into a parameterized format to improve readability and reuse. After that, I
reviewed how parameterized tests work in Spring Boot using [Baeldung’s guide](https://www.baeldung.com/parameterized-tests-junit-5)
to fully understand their behavior and ensure proper implementation.
- For the `/time` endpoint, I then wrote a unit test using Mockito to mock the `TimeProvider`, and an integration test 
using `TestRestTemplate` to validate HTTP response, content type, and correct serialization of the `TimeDTO`.
- To enable HTTP/2 and SSL support, it was necessary to install a newer version of Curl, something I had never needed to do before. 
During this process, I encountered an issue because my previous Curl version — which I didn’t want to remove — was located
in the Windows/System directory. I wasn’t able to specify a different path for this variable, apparently because the system
path takes precedence over user-defined paths. As a result, when performing the manual verifications, I had to use the
full path to the new Curl version.
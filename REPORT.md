# Lab 2 Web Server -- Project Report

## Description of Changes
### Customize the Whitelabel Error Page
For the first task, custom HTML templates were created to handle different error scenarios within the application.
Separate HTML files were developed for the most common errors, specifically:
- Created separate HTML templates for:
    - 404 Not Found (`404.html`)
    - 500 Internal Server Error (`500.html`)
  - Generic errors (`error.html`)
A global CSS stylesheet (`styles.css`) was added to provide consistent styling across all error pages, ensuring uniform
typography, colors, spacing, and button design. Additionally, a `TestErrorController` was implemented with endpoints
that simulate different server error scenarios, including internal server errors (500), unsupported HTTP versions
(505), and generic errors (418); these endpoints are primarily used for integration testing. To validate the correct
rendering and content of each error template, a `PageErrorIntegrationTest` was developed, confirming that the
appropriate HTML pages are returned for each case. Finally, KDoc documentation was added to both the controller and
test classes to clarify their purpose and functionality within the project.

### Time Endpoint
The `TimeController` and `TimeService` were implemented to provide the current server time through the `/time` endpoint, 
following the specifications outlined in the given guide. A `TimeDTO` data class was created to serialize the current
time into JSON format, ensuring proper structure and compatibility with client requests. 
In addition, both unit and integration tests were added to ensure reliability and correctness.
- **Unit Test (`TimeControllerUnitTest`)**: Uses a mocked `TimeProvider` to verify that `TimeController` returns a predictable, fixed timestamp.
- **Integration Test (`TimeControllerIntegrationTest`)**: Uses `TestRestTemplate` to make an HTTP request to `/time` and validates the response status, content type, and that the returned timestamp is valid.

### Enable HTTP/2 and SSL Support
A self-signed certificate was created following the provided script instructions using WSL. Subsequently, a PKCS12
keystore file was generated to contain both the certificate and its corresponding private key, and the `application.yml`
file was configured accordingly. Afterward, it was necessary to download an updated version of Curl that included
nghttp2 support, which enabled the successful execution of manual verifications, all of which produced the expected
responses.

Once this setup was completed, the integration tests began to fail because the application was configured to use HTTPS,
while Spring Boot’s default `TestRestTemplate` does not trust self-signed certificates. As a result, requests to
https://localhost could not be processed successfully. With the guidance of a colleague, I was able to identify the
correct approach to configure the `TestRestTemplate` for self-signed certificates. To resolve the issue, a custom 
`CustomTestConfig` class was implemented to replace the default bean with one that accepts all SSL certificates. The solution
involved creating a custom `SSLContext` that trusts any certificate, constructing an `HttpClient` configured with this
context and a `NoopHostnameVerifier`, and finally registering a TestRestTemplate that utilizes the customized HTTP client.

## Technical Decisions
- **Spring Boot Integration**: Used `@RestController` and `ResponseStatusException` to simulate specific HTTP errors while leveraging Spring Boot’s error handling mechanism.
- **Template Structure**: Chose to use simple HTML templates linked with a common CSS file to maintain a consistent look and feel across error pages.
- **Integration Testing**: Used `TestRestTemplate` and `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` to perform end-to-end tests of error page rendering and the `/time` endpoint.
- **Unit Testing**: Used Mockito to mock `TimeProvider` in unit tests, allowing deterministic verification of controller logic without depending on system time.
- **Custom Error Messages**: Designed meaningful messages and navigation buttons for users to improve user experience when an error occurs.
- **HTTPS Testing with Self-Signed Certificates**: Created a custom `CustomTestConfig` to override the default `TestRestTemplate` with one that accepts all SSL certificates, allowing integration tests to successfully interact with endpoints served over HTTPS using a self-signed certificate.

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
- when running integration tests against HTTPS endpoints with a self-signed certificate, I initially faced test failures
because the default `TestRestTemplate` did not trust the certificate. By creating a custom `CustomTestConfig` that configured 
a `TestRestTemplate` to accept all SSL certificates, I learned how to adapt testing frameworks to secure environments. 
This process taught me both the technical steps of configuring SSL in tests and the broader lesson of designing tests 
that work under realistic security constraints without compromising the actual application’s security.

## Issue with CI
When pushing to the repository, the CI pipeline fails at the step:
- Validate Gradle wrapper
However, when running ./gradlew test locally, all tests pass successfully, and executing ./gradlew check also builds
correctly without any issues. The Gradle setup has not been modified at any point, except for adding the necessary
dependencies in the build.gradle file.

I do not understand why the CI is failing, since the project builds and tests successfully in the local environment.

### gradlew test
![img.png](images/gradlew_test.png)

### gradlew check
![img.png](images/gradlew_check.png)

### gradlew bootRun
![img_2.png](images/gradlew_bootRun.png)
package es.unizar.webeng.lab2

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType

/**
 * Integration tests for verifying that custom error pages are displayed correctly
 * for different HTTP error conditions in the application.
 *
 * Uses a Spring Boot embedded server (`RANDOM_PORT`) and [TestRestTemplate] to
 * perform HTTP requests to endpoints that trigger specific errors.
 *
 * Error scenarios tested include:
 * - 404 Not Found
 * - 500 Internal Server Error
 * - 505 HTTP Version Not Supported
 * - Generic/unknown errors (e.g., 418 I'm a teapot)
 *
 * The parameterized test [error templates display correctly] is used to check multiple
 * endpoints and error templates efficiently.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(CustomTestConfig::class)
class PageErrorIntegrationTest {
    @LocalServerPort
    private val port = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    /**
     * Parameterized test to verify that custom error templates are displayed correctly
     * for different HTTP error scenarios.
     *
     * Each row in the [CsvSource] provides:
     *  - [path]: the endpoint to trigger the error
     *  - [codeStr]: the expected HTTP status code as a string (nullable for generic errors)
     *  - [title]: the expected title text displayed in the error template
     *
     * The test performs an HTTP GET request with `Accept: text/html` headers and asserts that:
     * 1. If a numeric [codeStr] is provided, the response status matches it.
     * 2. The `<h1>` element contains the numeric code when available.
     * 3. The `<h2>` element contains the expected error title.
     *
     * This approach allows testing multiple error pages in a single parameterized test.
     */
    @ParameterizedTest
    @CsvSource(
        "/,404,Page Not Found",
        "/test-500,500,Internal Server Error",
        "/test-generic-error,,Something Went Wrong",
        "/test-505,,Something Went Wrong",
    )
    fun `error templates display correctly`(
        path: String,
        codeStr: String?,
        title: String,
    ) {
        val headers =
            HttpHeaders().apply {
                accept = listOf(MediaType.TEXT_HTML)
            }
        val entity = HttpEntity<String>(headers)

        val localhostUrl = "https://localhost:$port$path"

        val response =
            restTemplate.exchange(
                localhostUrl,
                HttpMethod.GET,
                entity,
                String::class.java,
            )

        val code = codeStr?.toIntOrNull()
        if (code != null) {
            assertThat(response.statusCode.value()).isEqualTo(code)
            assertThat(response.body).contains("<h1>$code</h1>")
        }
        assertThat(response.body).contains("<h2>$title</h2>")
    }
}

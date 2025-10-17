package es.unizar.webeng.lab2

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.http.HttpStatus
import java.time.LocalDateTime

/**
 * Integration test for [TimeController].
 *
 * Verifies that the /time endpoint returns a valid [TimeDTO] with the current timestamp,
 * responds with HTTP 200 OK, and has the correct Content-Type header.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(CustomTestConfig::class)
class TimeControllerIntegrationTest {
    @LocalServerPort
    private val port = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    /**
     * Tests that the /time endpoint returns the current time correctly.
     *
     * - Sends a GET request to the /time endpoint.
     * - Verifies the HTTP status code is 200 OK.
     * - Verifies the Content-Type is application/json.
     * - Asserts that the returned [TimeDTO] is not null and the timestamp is
     *   before or equal to the current system time.
     */
    @Test
    fun `time endpoint returns current time`() {
        val response =
            restTemplate.getForEntity(
                "https://localhost:$port/time",
                TimeDTO::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.headers.contentType?.toString()).startsWith("application/json")

        val timeDto = response.body
        assertThat(timeDto).isNotNull
        assertThat(timeDto!!.time).isBeforeOrEqualTo(LocalDateTime.now())
    }
}

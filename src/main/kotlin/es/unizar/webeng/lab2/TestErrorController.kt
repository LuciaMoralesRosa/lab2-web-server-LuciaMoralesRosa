package es.unizar.webeng.lab2

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

/**
 * Controller providing test endpoints to simulate various HTTP errors.
 *
 * These endpoints are used in integration tests to verify that the custom
 * error pages (404, 500, 505, and generic) are displayed correctly.
 */
@RestController
class TestErrorController {
    /**
     * Simulates a server-side error (500 Internal Server Error).
     *
     * This endpoint throws a [RuntimeException], which is handled by Spring Boot
     * and results in the 500 error template being displayed.
     *
     * @throws RuntimeException always thrown to simulate a server error
     */
    @GetMapping("/test-500")
    fun trigger500(): String = throw RuntimeException("Simulated server error")

    /**
     * Simulates an HTTP 505 "HTTP Version Not Supported" error.
     *
     * Throws a [ResponseStatusException] with status 505, triggering Spring Boot
     * to render the generic error template for non-standard HTTP errors.
     *
     * @throws ResponseStatusException always thrown to simulate HTTP 505
     */
    @GetMapping("/test-505")
    fun trigger505(): Nothing =
        throw ResponseStatusException(
            HttpStatus.HTTP_VERSION_NOT_SUPPORTED,
            "Simulated 505",
        )

    /**
     * Simulates a generic or non-standard error (HTTP 418 "I'm a teapot").
     *
     * Throws a [ResponseStatusException] with status 418, which allows testing
     * the generic error template used for unknown errors.
     *
     * @throws ResponseStatusException always thrown to simulate HTTP 418
     */
    @GetMapping("/test-generic-error")
    fun triggerGeneric(): Nothing =
        throw ResponseStatusException(
            HttpStatus.I_AM_A_TEAPOT,
            "Simulated 418",
        )
}

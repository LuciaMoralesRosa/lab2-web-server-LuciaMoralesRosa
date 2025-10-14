package es.unizar.webeng.lab2

import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

/**
 * Data Transfer Object representing the current time.
 *
 * @property time the current timestamp
 */
data class TimeDTO(
    val time: LocalDateTime,
)

/**
 * Interface defining a provider of the current time.
 */
interface TimeProvider {
    /**
     * Returns the current date and time.
     *
     * @return current [LocalDateTime]
     */
    fun now(): LocalDateTime
}

/**
 * Service implementation of [TimeProvider] that returns the actual system time.
 */
@Service
class TimeService : TimeProvider {
    override fun now(): LocalDateTime = LocalDateTime.now()
}

/**
 * Extension function to convert a [LocalDateTime] to a [TimeDTO].
 *
 * @receiver [LocalDateTime] to convert
 * @return corresponding [TimeDTO] object
 */
fun LocalDateTime.toDTO(): TimeDTO = TimeDTO(time = this)

/**
 * REST controller exposing an endpoint to retrieve the current time.
 *
 * @property service the [TimeProvider] used to obtain the current time
 */
@RestController
class TimeController(
    private val service: TimeProvider,
) {
    /**
     * GET endpoint that returns the current time as a [TimeDTO].
     *
     * @return current time wrapped in [TimeDTO]
     */
    @GetMapping("/time")
    fun time(): TimeDTO = service.now().toDTO()
}

package es.unizar.webeng.lab2.pageerrorintegrationtest

import es.unizar.webeng.lab2.TimeController
import es.unizar.webeng.lab2.TimeProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.time.LocalDateTime

/**
 * Unit test for [TimeController].
 *
 * This test verifies that the controller correctly returns the time
 * provided by a [TimeProvider]. A mock [TimeProvider] is used to
 * supply a fixed time, allowing deterministic testing independent
 * of the system clock.
 */
class TimeControllerUnitTest {
    private val fixedTime = LocalDateTime.of(2025, 10, 14, 12, 0)
    private val mockProvider: TimeProvider = mock(TimeProvider::class.java)

    private val controller = TimeController(mockProvider)

    /**
     * Tests that the /time endpoint returns the mocked time from the
     * [TimeProvider] instead of the real system time.
     *
     * The mock is configured to return [fixedTime], and the test
     * asserts that the controller returns this exact value.
     */
    @Test
    fun `time endpoint returns mocked time`() {
        `when`(mockProvider.now()).thenReturn(fixedTime)

        val result = controller.time()
        assertThat(result.time).isEqualTo(fixedTime)
    }
}
